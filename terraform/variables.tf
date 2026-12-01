variable "cluster_name" {
  description = "Name of the Minikube cluster"
  type        = string
  default     = "relay-cluster"
}

variable "nodes" {
  description = "Number of nodes in the cluster (1 control plane, 2 workers)"
  type        = number
  default     = 3
}

variable "memory" {
  description = "Memory allocation for the cluster (e.g., 2gb)"
  type        = string
  default     = "2gb"
}