terraform {
  required_providers {
    minikube = {
      source  = "scott-the-programmer/minikube"
      version = "0.8.0"
    }
    kubernetes = {
      source  = "hashicorp/kubernetes"
      version = "2.30.0"
    }
    null = {
      source  = "hashicorp/null"
      version = "3.2.2"
    }
  }
}

# Configures the Kubernetes provider to talk to the Minikube cluster we create below
provider "kubernetes" {
  host                   = minikube_cluster.relay.host
  client_certificate     = minikube_cluster.relay.client_certificate
  client_key             = minikube_cluster.relay.client_key
  cluster_ca_certificate = minikube_cluster.relay.cluster_ca_certificate
}