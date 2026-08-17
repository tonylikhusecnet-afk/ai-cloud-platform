# ==============================================================
# VPC
# ==============================================================

resource "aws_vpc" "ai_platform" {
  cidr_block = var.vpc_cidr

  enable_dns_support   = true
  enable_dns_hostnames = true

  tags = {
    Name = "${var.project_name}-${var.environment}-vpc"
  }
}

# ==============================================================
# Internet Gateway
# ==============================================================

resource "aws_internet_gateway" "ai_platform" {
  vpc_id = aws_vpc.ai_platform.id

  tags = {
    Name = "${var.project_name}-${var.environment}-igw"
  }
}

# ==============================================================
# Public Subnets
# ==============================================================

resource "aws_subnet" "public" {
  count = length(var.availability_zones)

  vpc_id = aws_vpc.ai_platform.id

  cidr_block = cidrsubnet(
    var.vpc_cidr,
    8,
    count.index
  )

  availability_zone = var.availability_zones[count.index]

  map_public_ip_on_launch = true

  tags = {
    Name = "${var.project_name}-${var.environment}-public-${count.index + 1}"

    "kubernetes.io/role/elb" = "1"
  }
}

# ==============================================================
# Private Subnets
# ==============================================================

resource "aws_subnet" "private" {
  count = length(var.availability_zones)

  vpc_id = aws_vpc.ai_platform.id

  cidr_block = cidrsubnet(
    var.vpc_cidr,
    8,
    count.index + 10
  )

  availability_zone = var.availability_zones[count.index]

  map_public_ip_on_launch = false

  tags = {
    Name = "${var.project_name}-${var.environment}-private-${count.index + 1}"

    "kubernetes.io/role/internal-elb" = "1"
  }
}

# ==============================================================
# Public Route Table
# ==============================================================

resource "aws_route_table" "public" {
  vpc_id = aws_vpc.ai_platform.id

  route {
    cidr_block = "0.0.0.0/0"

    gateway_id = aws_internet_gateway.ai_platform.id
  }

  tags = {
    Name = "${var.project_name}-${var.environment}-public-rt"
  }
}

# ==============================================================
# Public Route Associations
# ==============================================================

resource "aws_route_table_association" "public" {
  count = length(aws_subnet.public)

  subnet_id = aws_subnet.public[count.index].id

  route_table_id = aws_route_table.public.id
}

# ==============================================================
# Elastic IP for NAT Gateway
# ==============================================================

resource "aws_eip" "nat" {
  count = length(aws_subnet.public)

  domain = "vpc"

  depends_on = [
    aws_internet_gateway.ai_platform
  ]

  tags = {
    Name = "${var.project_name}-${var.environment}-nat-eip-${count.index + 1}"
  }
}

# ==============================================================
# NAT Gateways
# ==============================================================

resource "aws_nat_gateway" "ai_platform" {
  count = length(aws_subnet.public)

  allocation_id = aws_eip.nat[count.index].id

  subnet_id = aws_subnet.public[count.index].id

  depends_on = [
    aws_internet_gateway.ai_platform
  ]

  tags = {
    Name = "${var.project_name}-${var.environment}-nat-${count.index + 1}"
  }
}

# ==============================================================
# Private Route Tables
# ==============================================================

resource "aws_route_table" "private" {
  count = length(var.availability_zones)

  vpc_id = aws_vpc.ai_platform.id

  route {
    cidr_block = "0.0.0.0/0"

    nat_gateway_id = aws_nat_gateway.ai_platform[count.index].id
  }

  tags = {
    Name = "${var.project_name}-${var.environment}-private-rt-${count.index + 1}"
  }
}

# ==============================================================
# Private Route Associations
# ==============================================================

resource "aws_route_table_association" "private" {
  count = length(aws_subnet.private)

  subnet_id = aws_subnet.private[count.index].id

  route_table_id = aws_route_table.private[count.index].id
}

# ==============================================================
# VPC Flow Logs IAM Role
# ==============================================================

resource "aws_iam_role" "vpc_flow_logs" {
  name = "${var.project_name}-${var.environment}-vpc-flow-logs"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"

    Statement = [
      {
        Effect = "Allow"

        Principal = {
          Service = "vpc-flow-logs.amazonaws.com"
        }

        Action = "sts:AssumeRole"
      }
    ]
  })
}

resource "aws_iam_role_policy_attachment" "vpc_flow_logs" {
  role = aws_iam_role.vpc_flow_logs.name

  policy_arn = "arn:aws:iam::aws:policy/service-role/AmazonVPCFlowLogsDeliveryRolePolicy"
}

# ==============================================================
# VPC Flow Logs
# ==============================================================

resource "aws_flow_log" "ai_platform" {
  vpc_id = aws_vpc.ai_platform.id

  traffic_type = "ALL"

  iam_role_arn = aws_iam_role.vpc_flow_logs.arn

  log_destination_type = "cloud-watch-logs"

  log_destination = aws_cloudwatch_log_group.vpc_flow_logs.arn

  tags = {
    Name = "${var.project_name}-${var.environment}-vpc-flow-logs"
  }
}

# ==============================================================
# CloudWatch Log Group
# ==============================================================

resource "aws_cloudwatch_log_group" "vpc_flow_logs" {
  name = "/aws/vpc/${var.project_name}/${var.environment}"

  retention_in_days = 30
}