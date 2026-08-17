# ==============================================================
# General
# ==============================================================

variable "project_name" {
  description = "Project name"

  type    = string
  default = "ai-cloud-platform"
}

variable "environment" {
  description = "Deployment environment"

  type    = string
  default = "dev"

  validation {
    condition = contains(
      ["dev", "staging", "production"],
      var.environment
    )

    error_message = "Environment must be dev, staging, or production."
  }
}

variable "aws_region" {
  description = "AWS region"

  type    = string
  default = "ap-east-1"
}

# ==============================================================
# Networking
# ==============================================================

variable "vpc_cidr" {
  description = "VPC CIDR"

  type    = string
  default = "10.20.0.0/16"
}

variable "availability_zones" {
  description = "Availability zones"

  type = list(string)

  default = [
    "ap-east-1a",
    "ap-east-1b",
    "ap-east-1c"
  ]
}

# ==============================================================
# EKS
# ==============================================================

variable "kubernetes_version" {
  description = "EKS Kubernetes version"

  type    = string
  default = "1.33"
}

variable "node_instance_types" {
  description = "EKS worker node instance types"

  type = list(string)

  default = [
    "t3.large"
  ]
}

variable "node_desired_size" {
  description = "Desired EKS node count"

  type    = number
  default = 2
}

variable "node_min_size" {
  description = "Minimum EKS node count"

  type    = number
  default = 2
}

variable "node_max_size" {
  description = "Maximum EKS node count"

  type    = number
  default = 5
}

# ==============================================================
# Database
# ==============================================================

variable "database_name" {
  description = "PostgreSQL database name"

  type    = string
  default = "ai_platform"
}

variable "database_username" {
  description = "PostgreSQL username"

  type    = string
  default = "ai_admin"
}

variable "database_instance_class" {
  description = "RDS instance class"

  type    = string
  default = "db.t4g.medium"
}

variable "database_engine_version" {
  description = "PostgreSQL engine version"

  type    = string
  default = "16"
}

variable "database_storage_gb" {
  description = "RDS storage in GB"

  type    = number
  default = 50
}

variable "database_port" {
  description = "PostgreSQL port"

  type    = number
  default = 5432
}

# ==============================================================
# Redis
# ==============================================================

variable "redis_node_type" {
  description = "ElastiCache Redis node type"

  type    = string
  default = "cache.t4g.small"
}

# ==============================================================
# Tags
# ==============================================================

variable "owner" {
  description = "Infrastructure owner"

  type    = string
  default = "AI-Team"
}