# Relay Demonstration Guide

Use this guide to demonstrate the running application, Kubernetes resilience, rolling updates, and cleanup.

> **Before you begin**
>
> The Minikube profile must be running and the `relay-cluster` context must be active.
>
> ```bash
> kubectl get nodes
> ```

Set the cluster IP once and reuse it in the following commands:

```bash
MINIKUBE_IP=$(minikube ip -p relay-cluster)
```

---

## 1. Demonstrate the Application

### Send a message

```bash
curl -X POST "http://${MINIKUBE_IP}:30080/api/messages" \
  -H "Content-Type: application/json" \
  -d '{"sender":"alice","recipient":"bob","content":"Handover: Ticket 4471 escalated."}'
```

### Read the recipient inbox

```bash
curl "http://${MINIKUBE_IP}:30080/api/messages/bob"
```

### Verify database persistence

Open a SQL shell and confirm that the message is stored in PostgreSQL:

```bash
kubectl exec -it deploy/relay-db -- \
  psql -U relay -d relay \
  -c "SELECT * FROM messages;"
```

---

## 2. Demonstrate High Availability

### Check pod placement

```bash
kubectl get pods -o wide
```

Record the node running `relay-app`, for example `relay-cluster-m02`.

### Generate continuous health traffic

Leave this running in **Terminal 1**:

```bash
while true; do
  curl -s -o /dev/null -w "%{http_code}\n" \
    "http://${MINIKUBE_IP}:30080/actuator/health"
  sleep 0.5
done
```

### Drain the application node

In **Terminal 2**, replace `relay-cluster-m02` with the actual node name:

```bash
kubectl drain relay-cluster-m02 \
  --ignore-daemonsets \
  --delete-emptydir-data \
  --force
```

Observe Kubernetes schedule the replacement pod to another node while the health traffic continues.

### Stop the traffic check

Return to **Terminal 1** and press <kbd>Ctrl</kbd>+<kbd>C</kbd>.

### Restore the node

```bash
kubectl uncordon relay-cluster-m02
```

---

## 3. Demonstrate a Rolling Update

### Trigger a configuration update

```bash
kubectl set env deployment/relay-app UPDATE_VERSION=2
```

### Watch the rollout

```bash
kubectl rollout status deployment/relay-app
```

Kubernetes starts a new pod, waits for its readiness probe, and only then removes an old pod.

---

## 4. Teardown

From the repository root, destroy the Terraform-managed cluster and remove its resources:

```bash
cd terraform
terraform destroy -auto-approve
```
