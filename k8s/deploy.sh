#!/bin/bash
# Deploy FeatureFlow to Kubernetes in dependency order
set -e

echo "=== Deploying FeatureFlow to Kubernetes ==="

echo "[1/6] Creating namespace..."
kubectl apply -f namespace.yaml

echo "[2/6] Creating secrets and configmaps..."
kubectl apply -f secrets.yaml
kubectl apply -f configmap.yaml
kubectl apply -f gateway.yaml  # nginx ConfigMap needed before gateway Deployment

echo "[3/6] Deploying infrastructure (databases + RabbitMQ)..."
kubectl apply -f postgres.yaml
kubectl apply -f mongodb.yaml
kubectl apply -f rabbitmq.yaml

echo "[4/6] Waiting for infrastructure to be ready..."
kubectl rollout status deployment/flag-db -n featureflow --timeout=120s
kubectl rollout status deployment/rollout-db -n featureflow --timeout=120s
kubectl rollout status deployment/notification-db -n featureflow --timeout=120s
kubectl rollout status deployment/mongodb -n featureflow --timeout=120s
kubectl rollout status deployment/rabbitmq -n featureflow --timeout=120s

echo "[5/6] Deploying microservices..."
kubectl apply -f flag-service.yaml
kubectl apply -f rollout-service.yaml
kubectl apply -f analytics-service.yaml
kubectl apply -f notification-service.yaml

echo "[6/6] Deploying gateway..."
kubectl apply -f gateway.yaml

echo ""
echo "=== Deployment complete! ==="
echo "Gateway available at: http://localhost:30080"
echo ""
echo "Check status with:"
echo "  kubectl get pods -n featureflow"
echo "  kubectl get hpa -n featureflow"
