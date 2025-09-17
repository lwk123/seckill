package com.seckill.flink;

import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.functions.RichFlatMapFunction;
import org.apache.flink.api.common.serialization.SimpleStringSchema;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.flink.connector.redis.RedisSink;
import org.apache.flink.connector.redis.config.RedisConfig;
import org.apache.flink.connector.redis.mapper.RedisMapper;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.util.Collector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 秒杀风控分析任务
 * 实时分析用户秒杀行为，检测异常模式
 */
public class SeckillRiskAnalysisJob {
    
    private static final Logger LOG = LoggerFactory.getLogger(SeckillRiskAnalysisJob.class);
    
    public static void main(String[] args) throws Exception {
        final StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
        
        // 配置Kafka源
        KafkaSource<String> source = KafkaSource.<String>builder()
            .setBootstrapServers("kafka:9092")
            .setTopics("seckill-events")
            .setGroupId("flink-risk-group")
            .setStartingOffsets(OffsetsInitializer.earliest())
            .setValueOnlyDeserializer(new SimpleStringSchema())
            .build();
        
        // 创建数据流
        DataStream<String> stream = env.fromSource(
            source,
            WatermarkStrategy.forBoundedOutOfOrderness(Duration.ofSeconds(5)),
            "Kafka Source"
        );
        
        // 风控分析处理
        DataStream<RiskEvent> riskStream = stream
            .flatMap(new SeckillEventParser())
            .keyBy(event -> event.userId)
            .flatMap(new RiskAnalyzer());
        
        // 输出到Redis
        RedisConfig redisConfig = new RedisConfig.Builder()
            .setHost("redis")
            .setPort(6379)
            .setPassword("redis123")
            .build();
        
        riskStream.sinkTo(RedisSink.<RiskEvent>builder()
            .setRedisConfig(redisConfig)
            .setRedisMapper(new RiskEventRedisMapper())
            .build());
        
        env.execute("Seckill Risk Analysis Job");
    }
    
    // 秒杀事件解析器
    public static class SeckillEventParser extends RichFlatMapFunction<String, SeckillEvent> {
        @Override
        public void flatMap(String value, Collector<SeckillEvent> out) {
            try {
                String[] parts = value.split(":");
                if (parts.length == 2) {
                    SeckillEvent event = new SeckillEvent(
                        Long.parseLong(parts[0]),
                        Long.parseLong(parts[1]),
                        System.currentTimeMillis()
                    );
                    out.collect(event);
                }
            } catch (Exception e) {
                LOG.warn("Failed to parse seckill event: {}", value, e);
            }
        }
    }
    
    // 风控分析器
    public static class RiskAnalyzer extends RichFlatMapFunction<SeckillEvent, RiskEvent> {
        private transient Map<Long, UserBehavior> userBehaviors;
        
        @Override
        public void open(org.apache.flink.configuration.Configuration parameters) {
            userBehaviors = new HashMap<>();
        }
        
        @Override
        public void flatMap(SeckillEvent event, Collector<RiskEvent> out) {
            UserBehavior behavior = userBehaviors.getOrDefault(event.userId, new UserBehavior());
            
            // 更新用户行为
            behavior.addEvent(event.timestamp);
            userBehaviors.put(event.userId, behavior);
            
            // 风控规则检测
            if (behavior.getEventCount() > 10) { // 10秒内超过10次请求
                RiskEvent riskEvent = new RiskEvent(
                    event.userId,
                    "HIGH_FREQUENCY",
                    "用户" + event.userId + "在短时间内频繁请求",
                    System.currentTimeMillis()
                );
                out.collect(riskEvent);
                LOG.warn("高风险行为检测: {}", riskEvent);
            }
        }
    }
    
    // Redis映射器
    public static class RiskEventRedisMapper implements RedisMapper<RiskEvent> {
        @Override
        public String getKeyFromData(RiskEvent riskEvent) {
            return "risk:user:" + riskEvent.userId;
        }
        
        @Override
        public String getValueFromData(RiskEvent riskEvent) {
            return riskEvent.timestamp + ":" + riskEvent.riskType + ":" + riskEvent.description;
        }
        
        @Override
        public String getAdditionalKeyFromData(RiskEvent riskEvent) {
            return null;
        }
    }
    
    // 数据类
    public static class SeckillEvent {
        public long userId;
        public long productId;
        public long timestamp;
        
        public SeckillEvent(long userId, long productId, long timestamp) {
            this.userId = userId;
            this.productId = productId;
            this.timestamp = timestamp;
        }
    }
    
    public static class RiskEvent {
        public long userId;
        public String riskType;
        public String description;
        public long timestamp;
        
        public RiskEvent(long userId, String riskType, String description, long timestamp) {
            this.userId = userId;
            this.riskType = riskType;
            this.description = description;
            this.timestamp = timestamp;
        }
    }
    
    // 用户行为分析
    public static class UserBehavior {
        private int eventCount = 0;
        private long firstEventTime = 0;
        
        public void addEvent(long timestamp) {
            if (firstEventTime == 0) {
                firstEventTime = timestamp;
            }
            eventCount++;
            
            // 清理过期事件（10秒窗口）
            if (timestamp - firstEventTime > 10000) {
                reset();
                firstEventTime = timestamp;
            }
        }
        
        public int getEventCount() {
            return eventCount;
        }
        
        public void reset() {
            eventCount = 0;
            firstEventTime = 0;
        }
    }
}