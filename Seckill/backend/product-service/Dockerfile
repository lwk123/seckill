# 使用官方OpenJDK基础镜像
FROM eclipse-temurin:17-jdk-jammy

# 安装wait-for-it工具
RUN apt-get update && apt-get install -y wait-for-it && rm -rf /var/lib/apt/lists/*

# 设置工作目录
WORKDIR /app

# 复制构建好的jar文件和启动脚本
COPY target/product-service-*.jar app.jar
COPY startup.sh startup.sh

# 设置脚本可执行权限
RUN chmod +x startup.sh

# 暴露服务端口
EXPOSE 8081

# 设置JVM参数
ENV JAVA_OPTS="-Xms512m -Xmx512m -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:ParallelGCThreads=4 -XX:ConcGCThreads=2 -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/var/log/dump.hprof"

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 启动应用
ENTRYPOINT ["./startup.sh"]