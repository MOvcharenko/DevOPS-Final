# 1. Provision the Minikube Cluster
resource "minikube_cluster" "relay" {
  driver       = "docker"
  cluster_name = var.cluster_name
  nodes        = var.nodes
  memory       = var.memory
}

# 2. Deploy the Kubernetes Manifests
# This waits for the cluster to be ready, then applies the files in your k8s/ folder.
resource "null_resource" "deploy_manifests" {
  depends_on = [minikube_cluster.relay]

  triggers = {
    # Re-run if manifest files change
    manifest_hash = filemd5("${path.module}/../k8s/app.yaml")
  }

  provisioner "local-exec" {
    command = "kubectl apply -f ${path.module}/../k8s/"
  }
}