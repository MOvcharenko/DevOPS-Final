# Relay Application Runbook

This document outlines the operational procedures for the Relay messaging application.

## 1. Deploy the Application

### Deploy from Scratch

To deploy the application and infrastructure from scratch:

1. Ensure Docker is running.
2. Navigate to the Terraform directory:

   ```bash
   cd terraform
   ```

3. Initialize and apply the infrastructure:

   ```bash
   terraform init
   terraform apply -auto-approve
   ```

   This provisions the Minikube cluster and applies the Kubernetes manifests.

### Deploy a Code Update

When the cluster is already running, apply the updated manifests:

```bash
kubectl apply -f k8s/
```

Force a rollout to pull the latest image from GHCR:

```bash
kubectl rollout restart deployment/relay-app
```

## 2. Roll Back

If a new deployment causes crashes or fails health checks, Kubernetes keeps the previous ReplicaSet.

Roll back to the last working version:

```bash
kubectl rollout undo deployment/relay-app
```

Monitor the rollback progress:

```bash
kubectl rollout status deployment/relay-app
```

## 3. Troubleshoot an Outage

If the application becomes unreachable or returns errors, follow these three diagnostic steps in order.

### 1. Check Pod Status

Check whether the pods are running or are in `CrashLoopBackOff` or `ImagePullBackOff`:

```bash
kubectl get pods -l app=relay-app
```

### 2. Check the Application Logs

If a pod is restarting, review the logs for Java exceptions, such as database connection errors or out-of-memory kills:

```bash
kubectl logs -l app=relay-app --tail=50
```

### 3. Check Environment Variables and the Database

Verify that the pod loaded the ConfigMap and Secret successfully:

```bash
kubectl describe pod -l app=relay-app | grep -A 5 "Environment Variables from:"
```

Check whether the database pod is running:

```bash
kubectl get pods -l app=relay-db
```

