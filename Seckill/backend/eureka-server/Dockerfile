FROM openjdk:17-jdk-slim

WORKDIR /app

# 复制构建好的JAR文件
COPY target/eureka-server-1.0.0.jar app.jar

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$极速秒杀TZ /etc/localtime && echo $TZ > /etc/timezone

# 暴露端口
EXPOSE 8761

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]