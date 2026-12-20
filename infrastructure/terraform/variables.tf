variable "aws_region" { type = string default = "us-east-1" }
variable "private_subnet_ids" { type = list(string) }
variable "database_security_group_ids" { type = list(string) }
variable "cache_security_group_ids" { type = list(string) }
variable "kafka_security_group_ids" { type = list(string) }
variable "postgres_db" { type = string default = "citycompanion" }
variable "postgres_user" { type = string default = "citycompanion" }
variable "postgres_password" { type = string sensitive = true }
