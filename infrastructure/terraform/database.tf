# ==============================================================
# Database Password
# ==============================================================

resource "random_password" "database" {
  length = 32

  special = true

  override_special = "!#$%&*()-_=+[]{}<>:?"
}

# ==============================================================
# RDS Subnet Group
# ==============================================================

resource "aws_db_subnet_group" "ai_platform" {
  name = "${var.project_name}-${var.environment}-db"

  subnet_ids = aws_subnet.private[*].id

  tags = {
    Name = "${var.project_name}-${var.environment}-db-subnet-group"
  }
}

# ==============================================================
# RDS Security Group
# ==============================================================

resource "aws_security_group" "database" {
  name = "${var.project_name}-${var.environment}-database"

  description = "Security group for PostgreSQL"

  vpc_id = aws_vpc.ai_platform.id

  ingress {
    description = "PostgreSQL from VPC"

    from_port = var.database_port

    to_port = var.database_port

    protocol = "tcp"

    cidr_blocks = [
      var.vpc_cidr
    ]
  }

  egress {
    from_port = 0

    to_port = 0

    protocol = "-1"

    cidr_blocks = [
      "0.0.0.0/0"
    ]
  }

  tags = {
    Name = "${var.project_name}-${var.environment}-database-sg"
  }
}

# ==============================================================
# RDS PostgreSQL
# ==============================================================

resource "aws_db_instance" "postgres" {
  identifier = "${var.project_name}-${var.environment}-postgres"

  engine = "postgres"

  engine_version = var.database_engine_version

  instance_class = var.database_instance_class

  allocated_storage = var.database_storage_gb

  storage_type = "gp3"

  storage_encrypted = true

  db_name = var.database_name

  username = var.database_username

  password = random_password.database.result

  port = var.database_port

  db_subnet_group_name = aws_db_subnet_group.ai_platform.name

  vpc_security_group_ids = [
    aws_security_group.database.id
  ]

  multi_az = var.environment == "production"

  publicly_accessible = false

  backup_retention_period = var.environment == "production" ? 7 : 1

  backup_window = "03:00-04:00"

  maintenance_window = "sun:04:00-sun:05:00"

  auto_minor_version_upgrade = true

  deletion_protection = var.environment == "production"

  skip_final_snapshot = var.environment != "production"

  final_snapshot_identifier = var.environment == "production" ? "${var.project_name}-${var.environment}-final" : null

  performance_insights_enabled = true

  monitoring_interval = 60

  enabled_cloudwatch_logs_exports = [
    "postgresql",
    "upgrade"
  ]

  tags = {
    Name = "${var.project_name}-${var.environment}-postgres"
  }
}

# ==============================================================
# Redis Subnet Group
# ==============================================================

resource "aws_elasticache_subnet_group" "redis" {
  name = "${var.project_name}-${var.environment}-redis"

  subnet_ids = aws_subnet.private[*].id
}

# ==============================================================
# Redis Security Group
# ==============================================================

resource "aws_security_group" "redis" {
  name = "${var.project_name}-${var.environment}-redis"

  description = "Security group for Redis"

  vpc_id = aws_vpc.ai_platform.id

  ingress {
    description = "Redis from VPC"

    from_port = 6379

    to_port = 6379

    protocol = "tcp"

    cidr_blocks = [
      var.vpc_cidr
    ]
  }

  egress {
    from_port = 0

    to_port = 0

    protocol = "-1"

    cidr_blocks = [
      "0.0.0.0/0"
    ]
  }

  tags = {
    Name = "${var.project_name}-${var.environment}-redis-sg"
  }
}

# ==============================================================
# Redis
# ==============================================================

resource "aws_elasticache_replication_group" "redis" {
  replication_group_id = "${var.project_name}-${var.environment}"

  description = "Redis cache for AI Cloud Platform"

  engine = "redis"

  node_type = var.redis_node_type

  num_cache_clusters = var.environment == "production" ? 2 : 1

  port = 6379

  subnet_group_name = aws_elasticache_subnet_group.redis.name

  security_group_ids = [
    aws_security_group.redis.id
  ]

  automatic_failover_enabled = var.environment == "production"

  multi_az_enabled = var.environment == "production"

  at_rest_encryption_enabled = true

  transit_encryption_enabled = true

  auto_minor_version_upgrade = true

  snapshot_retention_limit = var.environment == "production" ? 7 : 1

  tags = {
    Name = "${var.project_name}-${var.environment}-redis"
  }
}

# ==============================================================
# Outputs
# ==============================================================

output "database_endpoint" {
  description = "PostgreSQL endpoint"

  value = aws_db_instance.postgres.address
}

output "database_port" {
  description = "PostgreSQL port"

  value = aws_db_instance.postgres.port
}

output "database_name" {
  description = "PostgreSQL database name"

  value = aws_db_instance.postgres.db_name
}

output "redis_endpoint" {
  description = "Redis endpoint"

  value = aws_elasticache_replication_group.redis.primary_endpoint_address
}