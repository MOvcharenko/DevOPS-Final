output "cluster_host" {
  description = "The Kubernetes API endpoint"
  value       = minikube_cluster.relay.host
}

output "kubeconfig_context" {
  description = "The kubectl context to use"
  value       = minikube_cluster.relay.cluster_name
}