output "backend_ecr_url" { value = aws_ecr_repository.backend.repository_url }
output "frontend_ecr_url" { value = aws_ecr_repository.frontend.repository_url }
output "ecs_cluster_name" { value = aws_ecs_cluster.main.name }
output "postgres_address" { value = aws_db_instance.postgres.address }
output "redis_endpoint" { value = aws_elasticache_cluster.redis.cache_nodes[0].address }
output "kafka_bootstrap_brokers_tls" { value = aws_msk_cluster.kafka.bootstrap_brokers_tls }
