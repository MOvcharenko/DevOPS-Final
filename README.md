# Relay - DevOps Final Project

## Overview
Relay is a lightweight internal messaging service built with Java Spring Boot and PostgreSQL. This repository contains the application code, container definitions, CI/CD pipeline, and the Terraform/Kubernetes infrastructure required to run it locally.

*   **Source Origin:** The application code is adapted from `SDT 213: Introduction to Software Engineering (FA26)`. All DevOps practices (Docker, CI/CD, Terraform, K8s) are new.

## Prerequisites (For a Clean Machine)
To run this project locally, you need:
*   [Docker Desktop](https://www.docker.com/products/docker-desktop/) (with WSL2 integration enabled)
*   [Minikube](https://minikube.sigs.k8s.io/docs/start/)
*   [Terraform](https://developer.hashicorp.com/terraform/downloads)
*   Java 17 & Maven
*   `kubectl` CLI

## Quick Start (Local Docker)
To run the app and database using Docker Compose:
1. `docker compose up --build -d`
2. Access the app at `http://localhost:8080/actuator/health`

## Kubernetes Deployment
To deploy the full 3-node cluster and application via Terraform:
1. `cd terraform`
2. `terraform init`
3. `terraform apply -auto-approve`
4. Wait ~2 minutes for the pods to initialize.
5. Get the service URL:
   ```bash
   minikube ip -p relay-cluster