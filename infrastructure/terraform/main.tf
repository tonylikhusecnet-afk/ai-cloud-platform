terraform {
  required_version = ">= 1.6.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }

    kubernetes = {
      source  = "hashicorp/kubernetes"
      version = "~> 2.38"
    }

    random = {
      source  = "hashicorp/random"
      version = "~> 3.7"
    }
  }

  # ------------------------------------------------------------
  # Optional remote state
  #
  # Uncomment after creating the Terraform state bucket.
  # ------------------------------------------------------------
  #
  # backend "s3" {
  #   bucket         = "your-terraform-state-bucket"
  #   key            = "ai-cloud-platform/terraform.tfstate"
  #   region         = "ap-east-1"
  #   encrypt        = true
  #   use_lockfile   = true
  # }
}

# ==============================================================
# AWS Provider
# ==============================================================

provider "aws" {
  region = var.aws_region

  default_tags {
    tags = {
      Project     = var.project_name
      Environment = var.environment
      ManagedBy   = "Terraform"
    }
  }
}

# ==============================================================
# Random suffix
# ==============================================================

resource "random_id" "suffix" {
  byte_length = 4
}

# ==============================================================
# Data: AWS Availability Zones
# ==============================================================

data "aws_availability_zones" "available" {
  state = "available"
}

# ==============================================================
# Data: AWS Account
# ==============================================================

data "aws_caller_identity" "current" {}

# ==============================================================
# EKS cluster authentication
# ==============================================================

data "aws_eks_cluster_auth" "cluster" {
  name = aws_eks_cluster.ai_platform.name
}