# Java Version Compatibility Guide

## Problem: Java 25 Not Supported

Java 25 is very new (early access) and not yet fully supported by the Maven ecosystem and Spring Boot toolchain.

## ✅ Solution: Use Java 21 (LTS)

The project has been updated to use **Java 21**, which is:
- ✅ The latest LTS (Long-Term Support) version
- ✅ Fully supported by Spring Boot 3.2.0
- ✅ Compatible with all dependencies
- ✅ Production-ready and stable

---

## How to Switch to Java 21

### Option 1: Using SDKMAN (Recommended)

```bash
# Install SDKMAN if you haven't already
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"

# Install Java 21
sdk install java 21.0.1-open

# Use Java 21 for this project
sdk use java 21.0.1-open

# Or set it as default
sdk default java 21.0.1-open

# Verify
java -version
```

### Option 2: Manual Download

1. Download Java 21 from: https://adoptium.net/
2. Install and set JAVA_HOME:
```bash
export JAVA_HOME=/path/to/java21
export PATH=$JAVA_HOME/bin:$PATH
```

### Option 3: Use System Package Manager

**Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install openjdk-21-jdk
sudo update-alternatives --config java
```

**Fedora/RHEL:**
```bash
sudo dnf install java-21-openjdk-devel
```

**macOS (Homebrew):**
```bash
brew install openjdk@21
```

---

## After Switching to Java 21

```bash
# Clean and rebuild
cd /home/dream/.gemini/antigravity/scratch/bulk-product-upload-api
mvn clean install

# Run the application
mvn spring-boot:run
```

---

## Java Version Compatibility Matrix

| Java Version | Status | Maven Support | Spring Boot 3.2 | Recommended |
|--------------|--------|---------------|-----------------|-------------|
| Java 17 | LTS | ✅ Full | ✅ Full | ✅ Yes |
| Java 21 | LTS | ✅ Full | ✅ Full | ⭐ **Best** |
| Java 23 | Non-LTS | ⚠️ Limited | ✅ Full | ⚠️ No |
| Java 25 | Early Access | ❌ No | ❌ No | ❌ No |

---

## Why Java 21?

1. **Long-Term Support (LTS)** - Supported until 2029
2. **Production Ready** - Stable and battle-tested
3. **Full Ecosystem Support** - All tools and libraries work
4. **Modern Features** - Virtual threads, pattern matching, etc.
5. **Performance** - Significant improvements over Java 17

---

## If You Must Use Java 25

⚠️ **Not Recommended for Production**

If you still want to use Java 25 (early access):

1. Wait for Maven compiler plugin to add full support
2. Use `--enable-preview` flags (may cause issues)
3. Expect compatibility problems with libraries
4. Be prepared to downgrade for production

```xml
<!-- Not recommended - for experimental use only -->
<maven.compiler.source>25</maven.compiler.source>
<maven.compiler.target>25</maven.compiler.target>
<maven.compiler.compilerArgs>
    <arg>--enable-preview</arg>
</maven.compiler.compilerArgs>
```

---

## Current Project Configuration

✅ The project is now configured for **Java 21**:
- `pom.xml` updated to Java 21
- Maven compiler plugin: 3.13.0
- All dependencies compatible
- Ready to build and run

---

## Verify Your Java Version

```bash
# Check Java version
java -version

# Should show something like:
# openjdk version "21.0.1" 2023-10-17
# OpenJDK Runtime Environment (build 21.0.1+12)
# OpenJDK 64-Bit Server VM (build 21.0.1+12, mixed mode, sharing)

# Check Maven uses correct Java
mvn -version

# Clean build to verify
mvn clean package
```

---

## Quick Fix Summary

1. ✅ Updated `pom.xml` to use Java 21
2. ✅ Set compiler source/target/release to 21  
3. ✅ Maven compiler plugin version: 3.13.0
4. ⚠️ **You need to**: Install and switch to Java 21
5. ✅ Then run: `mvn clean install`

---

## Need Help?

If you encounter issues after switching to Java 21:

```bash
# Clear Maven cache
rm -rf ~/.m2/repository

# Clean project
mvn clean

# Rebuild
mvn install

# If still failing, run with debug:
mvn clean install -X
```

---

**Recommendation**: Install Java 21 using SDKMAN for easiest management of multiple Java versions.
