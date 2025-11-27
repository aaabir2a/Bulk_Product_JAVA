# Deployment Guide

## Deployment Options

This guide covers multiple deployment strategies for the Bulk Product Upload API.

---

## 1. Local Development Deployment

### Using Maven
```bash
# Build and run
mvn clean package
mvn spring-boot:run

# Or run the JAR directly
java -jar target/bulk-product-upload-api-1.0.0.jar
```

### Using IDE
1. Import project as Maven project
2. Run `BulkProductUploadApiApplication.java`
3. Access at `http://localhost:8080`

---

## 2. Docker Deployment

### Single Container
```bash
# Build Docker image
docker build -t bulk-product-api:1.0.0 .

# Run container
docker run -d \
  -p 8080:8080 \
  -v /data/products:/app/storage \
  -e JWT_SECRET="your-secret-here" \
  --name bulk-product-api \
  bulk-product-api:1.0.0
```

### Docker Compose
```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Rebuild and restart
docker-compose up -d --build
```

---

## 3. AWS Deployment

### AWS Elastic Beanstalk

**Step 1: Prepare Application**
```bash
# Build JAR
mvn clean package -DskipTests

# Create deployment package
mkdir deployment
cp target/*.jar deployment/application.jar
cp .ebextensions deployment/
```

**Step 2: Create Elastic Beanstalk Application**
```bash
# Install EB CLI
pip install awsebcli

# Initialize
eb init -p "Corretto 17" bulk-product-api

# Create environment
eb create prod-env \
  --instance-type t3.medium \
  --envvars \
    JWT_SECRET=your-secret,\
    SPRING_DATASOURCE_URL=jdbc:postgresql://your-rds-host:5432/productdb,\
    STORAGE_LOCATION=/var/app/storage

# Deploy
eb deploy
```

**Step 3: Configure RDS**
```bash
# Create RDS PostgreSQL instance
aws rds create-db-instance \
  --db-instance-identifier product-db \
  --db-instance-class db.t3.micro \
  --engine postgres \
  --master-username dbuser \
  --master-user-password dbpass \
  --allocated-storage 20
```

### AWS ECS (Elastic Container Service)

**Step 1: Push Image to ECR**
```bash
# Login to ECR
aws ecr get-login-password --region us-east-1 | \
  docker login --username AWS --password-stdin <account-id>.dkr.ecr.us-east-1.amazonaws.com

# Create repository
aws ecr create-repository --repository-name bulk-product-api

# Tag and push
docker tag bulk-product-api:1.0.0 <account-id>.dkr.ecr.us-east-1.amazonaws.com/bulk-product-api:1.0.0
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/bulk-product-api:1.0.0
```

**Step 2: Create Task Definition**
```json
{
  "family": "bulk-product-api",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["FARGATE"],
  "cpu": "512",
  "memory": "1024",
  "containerDefinitions": [
    {
      "name": "app",
      "image": "<account-id>.dkr.ecr.us-east-1.amazonaws.com/bulk-product-api:1.0.0",
      "portMappings": [
        {
          "containerPort": 8080,
          "protocol": "tcp"
        }
      ],
      "environment": [
        {
          "name": "SPRING_DATASOURCE_URL",
          "value": "jdbc:postgresql://rds-host:5432/productdb"
        }
      ],
      "secrets": [
        {
          "name": "JWT_SECRET",
          "valueFrom": "arn:aws:secretsmanager:us-east-1:account-id:secret:jwt-secret"
        }
      ]
    }
  ]
}
```

**Step 3: Create Service**
```bash
aws ecs create-service \
  --cluster production \
  --service-name bulk-product-api \
  --task-definition bulk-product-api:1 \
  --desired-count 2 \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[subnet-xxx],securityGroups=[sg-xxx],assignPublicIp=ENABLED}"
```

---

## 4. Kubernetes Deployment

### Deployment Manifest
```yaml
# deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: bulk-product-api
spec:
  replicas: 3
  selector:
    matchLabels:
      app: bulk-product-api
  template:
    metadata:
      labels:
        app: bulk-product-api
    spec:
      containers:
      - name: app
        image: bulk-product-api:1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATASOURCE_URL
          value: "jdbc:postgresql://postgres-service:5432/productdb"
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: api-secrets
              key: jwt-secret
        volumeMounts:
        - name: storage
          mountPath: /app/storage
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 60
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 5
      volumes:
      - name: storage
        persistentVolumeClaim:
          claimName: product-storage-pvc
---
# service.yaml
apiVersion: v1
kind: Service
metadata:
  name: bulk-product-api-service
spec:
  type: LoadBalancer
  selector:
    app: bulk-product-api
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
---
# pvc.yaml
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: product-storage-pvc
spec:
  accessModes:
    - ReadWriteMany
  resources:
    requests:
      storage: 100Gi
```

### Deploy to Kubernetes
```bash
# Create secrets
kubectl create secret generic api-secrets \
  --from-literal=jwt-secret=your-secret-here

# Apply manifests
kubectl apply -f deployment.yaml

# Check status
kubectl get pods
kubectl get services

# View logs
kubectl logs -f deployment/bulk-product-api
```

---

## 5. Traditional Server Deployment

### Using Systemd (Linux)

**Step 1: Create Service File**
```bash
# /etc/systemd/system/bulk-product-api.service
[Unit]
Description=Bulk Product Upload API
After=network.target

[Service]
Type=simple
User=appuser
WorkingDirectory=/opt/bulk-product-api
ExecStart=/usr/bin/java -jar /opt/bulk-product-api/application.jar
Restart=on-failure
RestartSec=10

Environment="JWT_SECRET=your-secret"
Environment="SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/productdb"
Environment="STORAGE_LOCATION=/var/app/storage"

[Install]
WantedBy=multi-user.target
```

**Step 2: Deploy Application**
```bash
# Copy JAR
sudo mkdir -p /opt/bulk-product-api
sudo cp target/*.jar /opt/bulk-product-api/application.jar

# Create storage directory
sudo mkdir -p /var/app/storage
sudo chown appuser:appuser /var/app/storage

# Enable and start service
sudo systemctl enable bulk-product-api
sudo systemctl start bulk-product-api

# Check status
sudo systemctl status bulk-product-api

# View logs
sudo journalctl -u bulk-product-api -f
```

---

## 6. Environment-Specific Configuration

### Development
```properties
# application-dev.properties
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
logging.level.root=DEBUG
```

### Staging
```properties
# application-staging.properties
spring.jpa.hibernate.ddl-auto=validate
spring.datasource.url=jdbc:postgresql://staging-db:5432/productdb
logging.level.root=INFO
```

### Production
```properties
# application-prod.properties
spring.jpa.hibernate.ddl-auto=validate
spring.datasource.url=jdbc:postgresql://prod-db:5432/productdb
logging.level.root=WARN
springdoc.swagger-ui.enabled=false
```

### Activate Profile
```bash
# Command line
java -jar app.jar --spring.profiles.active=prod

# Environment variable
export SPRING_PROFILES_ACTIVE=prod
java -jar app.jar

# Docker
docker run -e SPRING_PROFILES_ACTIVE=prod bulk-product-api:1.0.0
```

---

## 7. Monitoring and Logging

### Application Metrics
```bash
# Prometheus metrics endpoint
curl http://localhost:8080/actuator/prometheus

# Custom metrics
curl http://localhost:8080/actuator/metrics/jvm.memory.used
```

### Centralized Logging
```yaml
# docker-compose.yml with ELK stack
version: '3.8'
services:
  app:
    image: bulk-product-api:1.0.0
    logging:
      driver: "json-file"
      options:
        max-size: "10m"
        max-file: "3"
    environment:
      - LOGGING_FILE_NAME=/logs/application.log
    volumes:
      - logs:/logs
  
  logstash:
    image: docker.elastic.co/logstash/logstash:8.5.0
    volumes:
      - logs:/logs
      - ./logstash.conf:/usr/share/logstash/pipeline/logstash.conf

volumes:
  logs:
```

---

## 8. Security Hardening

### SSL/TLS Configuration
```properties
# application.properties
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=changeit
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat
```

### Reverse Proxy (Nginx)
```nginx
upstream backend {
    server localhost:8080;
}

server {
    listen 80;
    server_name api.example.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name api.example.com;
    
    ssl_certificate /etc/ssl/certs/api.crt;
    ssl_certificate_key /etc/ssl/private/api.key;
    
    location / {
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # File upload size limit
        client_max_body_size 50M;
    }
}
```

---

## 9. Backup and Disaster Recovery

### Database Backup
```bash
# PostgreSQL backup
pg_dump -h localhost -U dbuser productdb > backup_$(date +%Y%m%d).sql

# Automated daily backup
0 2 * * * pg_dump -h localhost -U dbuser productdb | gzip > /backups/productdb_$(date +\%Y\%m\%d).sql.gz
```

### Storage Backup
```bash
# Sync to S3
aws s3 sync /var/app/storage s3://backup-bucket/storage/ \
  --storage-class STANDARD_IA

# Automated backup
0 3 * * * aws s3 sync /var/app/storage s3://backup-bucket/storage/$(date +\%Y\%m\%d)/
```

---

## Troubleshooting

### Common Issues

**Issue: Application won't start**
```bash
# Check logs
docker logs bulk-product-api
journalctl -u bulk-product-api -n 100

# Common causes:
# - Port 8080 already in use
# - Database connection failure
# - Missing environment variables
```

**Issue: Out of memory**
```bash
# Increase heap size
java -Xmx2g -jar application.jar

# Docker
docker run -e JAVA_OPTS="-Xmx2g" bulk-product-api:1.0.0
```

**Issue: Storage permission denied**
```bash
# Fix permissions
sudo chown -R appuser:appuser /var/app/storage
sudo chmod -R 755 /var/app/storage
```

---

## Performance Tuning

### JVM Options
```bash
java -Xms512m -Xmx2g \
     -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -XX:+HeapDumpOnOutOfMemoryError \
     -XX:HeapDumpPath=/logs/heapdump.hprof \
     -jar application.jar
```

### Database Connection Pool
```properties
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000
```

---

For production deployments, always:
- ✅ Use HTTPS
- ✅ Set strong JWT secret
- ✅ Enable monitoring
- ✅ Configure backup strategy
- ✅ Implement rate limiting
- ✅ Use environment variables for secrets
