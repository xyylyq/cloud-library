# Cloud Library Backend

智能图片协作管理系统后端，基于 Spring Boot、MyBatis-Plus、Redis + Caffeine、MinIO、WebSocket、Disruptor 和阿里云百炼 AI 绘图接口构建。

## 本地启动

1. 启动依赖服务：

   ```bash
   docker compose up -d mysql redis minio
   ```

   如果本机已经有 MySQL / Redis，可以只启动 MinIO：

   ```bash
   docker compose up -d minio
   ```

2. 确认 `src/main/resources/application.yml` 中数据库、Redis、MinIO 配置与本机一致。

3. 启动后端：

   ```bash
   mvn spring-boot:run
   ```

4. 健康检查：

   ```bash
   curl http://127.0.0.1:8123/api/health
   ```

## 关键能力

- 图片、图库、空间和空间成员管理
- 自定义注解 + AOP 基础权限校验
- Sa-Token 空间成员权限控制
- Redis + Caffeine 两级缓存
- MinIO 对象存储与图片元信息解析
- WebSocket 多人协作编辑
- Disruptor 高频协作事件异步处理
- CompletableFuture + 阿里云百炼 AI 绘图任务
