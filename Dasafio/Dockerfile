FROM jenkins/jenkins:lts-jdk21
USER root
RUN apt-get update && apt-get install -y curl unzip zip docker.io python3-pip && pip3 install --break-system-packages awscli && rm -rf /var/lib/apt/lists/*
USER jenkins
