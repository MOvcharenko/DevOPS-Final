1️⃣ Demonstrate the Application (REST API)

Send a message:

bash
curl -X POST http://<MINIKUBE_IP>:30080/api/messages \
  -H "Content-Type: application/json" \
  -d '{"sender": "alice", "recipient": "bob", "content": "Handover: Ticket 4471 escalated."}'
Read the inbox:

bash
curl http://<MINIKUBE_IP>:30080/api/messages/bob

Verify it hit the Database (Proof of Persistence):

bash
kubectl exec -it deploy/relay-db -- psql -U relay -d relay -c "SELECT * FROM messages;"

2️⃣ High Availability Demo (Failover)"

Check which node has the pods:

bash
kubectl get pods -o wide
(Note the node name for relay-app, e.g., relay-cluster-m02)

Start the continuous traffic loop (leave this running):

bash
while true; do curl -s -o /dev/null -w "%{http_code}\n" http://<MINIKUBE_IP>:30080/actuator/health; sleep 0.5; done
(In Terminal 2) Drain the node:
(Replace m02 with your actual node name)

bash
kubectl drain relay-cluster-m02 --ignore-daemonsets --delete-emptydir-data --force
(Back in Terminal 1)

Press Ctrl+C to stop the loop.

Restore the node:

bash
kubectl uncordon relay-cluster-m02

3️⃣ Rolling Update

Trigger a configuration update:

bash
kubectl set env deployment/relay-app UPDATE_VERSION=2
Watch the rollout:

bash
kubectl rollout status deployment/relay-app
"Kubernetes starts a new pod, waits for the readiness probe, then kills the old one."

4️⃣ Teardown (Clean up)
bash
cd terraform
terraform destroy -auto-approve