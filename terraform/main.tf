# 1. Provision the Minikube Cluster
resource "minikube_cluster" "relay" {
  driver       = "docker"
  cluster_name = var.cluster_name
  nodes        = var.nodes
  memory       = var.memory
}

# 2. Deploy the Kubernetes Manifests
resource "null_resource" "deploy_manifests" {
  depends_on = [minikube_cluster.relay]

  triggers = {
    # Re-run if manifest files change
    manifest_hash = filemd5("${path.module}/../k8s/app.yaml")
  }

  provisioner "local-exec" {
    command = <<EOT
      # 1. Apply all manifests
      kubectl apply -f ${path.module}/../k8s/
      
      # 2. Wait for the DB service to receive a ClusterIP
      echo "Waiting for db-service to get an IP..."
      while [ -z "$(kubectl get svc db-service -o jsonpath='{.spec.clusterIP}')" ]; do sleep 2; done
      
      # 3. Get the IP and Patch the ConfigMap dynamically
      DB_IP=$(kubectl get svc db-service -o jsonpath='{.spec.clusterIP}')
      echo "Database IP is $DB_IP. Updating ConfigMap..."
      kubectl patch configmap app-config --type merge -p "{\"data\":{\"DATABASE_URL\":\"jdbc:postgresql://$DB_IP:5432/relay\"}}"
      
      # 4. Restart the app so it picks up the new config
      echo "Restarting App deployment..."
      kubectl rollout restart deployment/relay-app
    EOT
  }
}
