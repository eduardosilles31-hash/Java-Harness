FROM eclipse-temurin:21-jdk-noble

ENV DEBIAN_FRONTEND=noninteractive

# git, just, curl, jq, unzip
RUN apt-get update && apt-get install -y --no-install-recommends \
    bash \
    ca-certificates \
    curl \
    git \
    jq \
    just \
    openssh-client \
    unzip \
    && rm -rf /var/lib/apt/lists/*

ARG GITLEAKS_VERSION=8.30.1
RUN ARCH="$(dpkg --print-architecture)" \
    && case "$ARCH" in \
         amd64) GL_ARCH="x64" ;; \
         arm64) GL_ARCH="arm64" ;; \
         *) echo "Unsupported arch: $ARCH" && exit 1 ;; \
       esac \
    && curl -fsSL "https://github.com/gitleaks/gitleaks/releases/download/v${GITLEAKS_VERSION}/gitleaks_${GITLEAKS_VERSION}_linux_${GL_ARCH}.tar.gz" \
       | tar -xz -C /usr/local/bin gitleaks \
    && chmod +x /usr/local/bin/gitleaks

RUN mkdir -p /workspace && chown ubuntu:ubuntu /workspace

USER ubuntu
WORKDIR /home/ubuntu

RUN curl -fsSL https://opencode.ai/install | bash
ENV PATH="/home/ubuntu/.opencode/bin:${PATH}"

RUN mkdir -p /home/ubuntu/.m2 /home/ubuntu/.local/share/opencode /workspace

WORKDIR /workspace
CMD ["bash"]
