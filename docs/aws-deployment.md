# AWS Deployment Scaffold

The Terraform in `infrastructure/terraform` provides the managed data and container foundations for Milestone 5:

- Amazon ECR repositories for backend and frontend images
- ECS cluster and CloudWatch log group
- PostgreSQL RDS database
- Amazon ElastiCache Redis cluster
- Amazon MSK Kafka cluster
- Network and security-group inputs

This is infrastructure scaffolding, not a complete production deployment. Before use, provide private subnet IDs and security-group IDs for each service, supply a strong `postgres_password`, and add ECS task definitions, services, load balancers, secrets, IAM roles, TLS certificates, and public/private network routing.

## Validate and plan

```powershell
cd infrastructure/terraform
terraform init
terraform fmt
terraform validate
terraform plan -var="postgres_password=replace-with-secret"
```

Store `postgres_password` and application JWT secrets outside source control. Use AWS Secrets Manager or an external environment/secret provider when running ECS.

## Container release sequence

```powershell
docker build -t lesgo-backend ./backend
docker build -t lesgo-frontend ./frontend
docker push <ACCOUNT_ID>.dkr.ecr.<REGION>.amazonaws.com/lesgo-backend:latest
docker push <ACCOUNT_ID>.dkr.ecr.<REGION>.amazonaws.com/lesgo-frontend:latest
```

The backend image must receive RDS, Redis, MSK, JWT, storage, and CORS environment values. The frontend image can remain Nginx-based, but its upstream host must point to the ECS backend service or an application load balancer.
