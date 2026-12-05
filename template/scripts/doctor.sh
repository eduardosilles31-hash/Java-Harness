#!/usr/bin/env bash
set -u

FAILS=0
WARNS=0

ok()   { printf "[OK]   %s\n" "$1"; }
warn() { printf "[WARN] %s\n" "$1"; WARNS=$((WARNS + 1)); }
fail() { printf "[FAIL] %s\n" "$1"; FAILS=$((FAILS + 1)); }

echo "=== Harness Environment Doctor ==="

# 1. Java (>= 21)
if command -v java >/dev/null 2>&1; then
    JAVA_VER=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
    JAVA_MAJOR=$(echo "$JAVA_VER" | awk -F '.' '{print $1}')
    if [ "${JAVA_MAJOR:-0}" -ge 21 ] 2>/dev/null; then
        ok "Java $JAVA_VER found"
    else
        fail "Java $JAVA_VER found, but Java >= 21 is required"
    fi
else
    fail "Java not found in PATH"
fi

# 2. Maven Wrapper
if [ -x "./mvnw" ]; then
    ok "Maven Wrapper (./mvnw) executable"
else
    fail "./mvnw missing or no permission to run (chmod +x mvnw)"
fi

# 3. just
if command -v just >/dev/null 2>&1; then
    ok "$(just --version)"
else
    fail "'just' not found"
fi

# 4. Git e Hooks
if command -v git >/dev/null 2>&1; then
    ok "$(git --version)"
    HOOKS_PATH=$(git config --get core.hooksPath || true)
    if [ "$HOOKS_PATH" = ".githooks" ]; then
        ok "Git hooks active (.githooks)"
    else
        warn "Git hooks not active in this repository (Run 'just hooks-install' at a real project)"
    fi
else
    fail "Git not found"
fi

# 5. Gitleaks (Obrigatório na sandbox/CI, opcional no host)
if command -v gitleaks >/dev/null 2>&1; then
    ok "Gitleaks $(gitleaks version 2>/dev/null || echo 'installed')"
else
    warn "Gitleaks not found on the host (Will run through sandbox/CI)"
fi

# 6. OpenCode
if command -v opencode >/dev/null 2>&1; then
    ok "OpenCode $(opencode --version 2>/dev/null || echo 'installed')"
else
    warn "OpenCode not found in this environment"
fi

echo "=================================="
echo "Summary: $FAILS fail(s), $WARNS warn(s)"

if [ "$FAILS" -gt 0 ]; then
    exit 1
fi
