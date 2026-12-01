FROM mcr.microsoft.com/devcontainers/java:21-bookworm

ARG COURSIER_BIN=/home/vscode/.local/share/coursier/bin
ENV PATH="${COURSIER_BIN}:${PATH}"
# Login shells reset PATH from /etc/profile, so add coursier's bin there too.
RUN echo "export PATH=\"${COURSIER_BIN}:\$PATH\"" > /etc/profile.d/coursier.sh

USER vscode

# Coursier's JVM launcher works on both amd64 and arm64 (Apple Silicon).
RUN curl -fsSL https://github.com/coursier/launchers/raw/master/coursier -o /tmp/coursier \
    && chmod +x /tmp/coursier \
    && /tmp/coursier install cs scala scalac scala-cli sbt scalafmt \
    && rm /tmp/coursier
