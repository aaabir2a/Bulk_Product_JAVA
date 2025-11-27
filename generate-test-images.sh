#!/bin/bash

# ========================================
# Test Image Generator Script
# ========================================
# Generates sample product images for testing
# the bulk upload API

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUTPUT_DIR="$SCRIPT_DIR/test-images"

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${YELLOW}========================================${NC}"
echo -e "${YELLOW}Test Image Generator${NC}"
echo -e "${YELLOW}========================================${NC}\n"

# Create output directory
mkdir -p "$OUTPUT_DIR"

# Check if ImageMagick is installed
if command -v convert >/dev/null 2>&1; then
    echo -e "${GREEN}✓ ImageMagick found${NC}"
    USE_IMAGEMAGICK=true
else
    echo -e "${YELLOW}⚠ ImageMagick not found - using simple file generation${NC}"
    USE_IMAGEMAGICK=false
fi

# Function to generate image with ImageMagick
generate_with_imagemagick() {
    local filename=$1
    local width=$2
    local height=$3
    local color=$4
    local text=$5
    
    convert -size ${width}x${height} \
        xc:${color} \
        -gravity center \
        -pointsize 48 \
        -fill white \
        -annotate +0+0 "${text}" \
        "$OUTPUT_DIR/$filename"
}

# Function to generate simple image file
generate_simple_file() {
    local filename=$1
    local size_kb=$2
    
    # Generate file with random data (simulates image)
    dd if=/dev/urandom of="$OUTPUT_DIR/$filename" bs=1024 count=$size_kb 2>/dev/null
    
    # Add JPEG header to make it recognizable
    printf '\xFF\xD8\xFF\xE0\x00\x10\x4A\x46\x49\x46' | cat - "$OUTPUT_DIR/$filename" > "$OUTPUT_DIR/temp" && mv "$OUTPUT_DIR/temp" "$OUTPUT_DIR/$filename"
}

echo "Generating test images..."

if [ "$USE_IMAGEMAGICK" = true ]; then
    # Generate images with ImageMagick
    generate_with_imagemagick "laptop.jpg" 800 600 "#2c3e50" "Laptop"
    generate_with_imagemagick "mouse.jpg" 800 600 "#3498db" "Mouse"
    generate_with_imagemagick "keyboard.jpg" 800 600 "#e74c3c" "Keyboard"
    generate_with_imagemagick "monitor.jpg" 800 600 "#2ecc71" "Monitor"
    generate_with_imagemagick "headphones.jpg" 800 600 "#9b59b6" "Headphones"
    generate_with_imagemagick "webcam.jpg" 800 600 "#f39c12" "Webcam"
    generate_with_imagemagick "speaker.jpg" 800 600 "#1abc9c" "Speaker"
    generate_with_imagemagick "tablet.jpg" 800 600 "#34495e" "Tablet"
    generate_with_imagemagick "phone.jpg" 800 600 "#e67e22" "Phone"
    generate_with_imagemagick "charger.jpg" 800 600 "#95a5a6" "Charger"
else
    # Generate simple files
    generate_simple_file "laptop.jpg" 150
    generate_simple_file "mouse.jpg" 120
    generate_simple_file "keyboard.jpg" 180
    generate_simple_file "monitor.jpg" 200
    generate_simple_file "headphones.jpg" 140
    generate_simple_file "webcam.jpg" 130
    generate_simple_file "speaker.jpg" 160
    generate_simple_file "tablet.jpg" 170
    generate_simple_file "phone.jpg" 155
    generate_simple_file "charger.jpg" 110
fi

# Create metadata JSON file
cat > "$OUTPUT_DIR/metadata.json" << 'EOF'
[
  {
    "name": "Gaming Laptop",
    "description": "High-performance gaming laptop with RTX 3080",
    "price": 1299.99,
    "category": "Electronics",
    "sku": "LAPTOP-001",
    "brand": "TechBrand",
    "weight": 2.5,
    "stockQuantity": 15
  },
  {
    "name": "Wireless Mouse",
    "description": "Ergonomic wireless mouse with 6 buttons",
    "price": 29.99,
    "category": "Accessories",
    "sku": "MOUSE-001",
    "brand": "TechBrand",
    "weight": 0.15,
    "stockQuantity": 50
  },
  {
    "name": "Mechanical Keyboard",
    "description": "RGB mechanical keyboard with Cherry MX switches",
    "price": 149.99,
    "category": "Accessories",
    "sku": "KEYBOARD-001",
    "brand": "TechBrand",
    "weight": 1.2,
    "stockQuantity": 30
  },
  {
    "name": "4K Monitor",
    "description": "27-inch 4K UHD monitor with HDR",
    "price": 399.99,
    "category": "Electronics",
    "sku": "MONITOR-001",
    "brand": "TechBrand",
    "weight": 5.5,
    "stockQuantity": 20
  },
  {
    "name": "Noise-Canceling Headphones",
    "description": "Premium wireless headphones with ANC",
    "price": 249.99,
    "category": "Audio",
    "sku": "HEADPHONES-001",
    "brand": "TechBrand",
    "weight": 0.3,
    "stockQuantity": 40
  },
  {
    "name": "1080p Webcam",
    "description": "Full HD webcam with auto-focus",
    "price": 79.99,
    "category": "Electronics",
    "sku": "WEBCAM-001",
    "brand": "TechBrand",
    "weight": 0.2,
    "stockQuantity": 35
  },
  {
    "name": "Bluetooth Speaker",
    "description": "Portable waterproof speaker with 20hr battery",
    "price": 59.99,
    "category": "Audio",
    "sku": "SPEAKER-001",
    "brand": "TechBrand",
    "weight": 0.6,
    "stockQuantity": 45
  },
  {
    "name": "10-inch Tablet",
    "description": "Android tablet with stylus support",
    "price": 299.99,
    "category": "Electronics",
    "sku": "TABLET-001",
    "brand": "TechBrand",
    "weight": 0.5,
    "stockQuantity": 25
  },
  {
    "name": "Smartphone",
    "description": "5G smartphone with 128GB storage",
    "price": 699.99,
    "category": "Electronics",
    "sku": "PHONE-001",
    "brand": "TechBrand",
    "weight": 0.18,
    "stockQuantity": 60
  },
  {
    "name": "Fast Charger",
    "description": "65W USB-C fast charger",
    "price": 39.99,
    "category": "Accessories",
    "sku": "CHARGER-001",
    "brand": "TechBrand",
    "weight": 0.12,
    "stockQuantity": 100
  }
]
EOF

# Create upload script
cat > "$OUTPUT_DIR/upload-test-products.sh" << 'EOF'
#!/bin/bash

# Upload test products to API
BASE_URL="http://localhost:8080"
TOKEN=""

# Check if token is provided
if [ -z "$1" ]; then
    echo "Usage: $0 <jwt-token>"
    echo ""
    echo "Example:"
    echo "  ./upload-test-products.sh eyJhbGc..."
    exit 1
fi

TOKEN=$1
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "Uploading test products..."

# Read metadata
METADATA=$(cat "$SCRIPT_DIR/metadata.json" | jq -c .)

# Upload products
curl -X POST "$BASE_URL/api/v1/products/bulk-upload" \
  -H "Authorization: Bearer $TOKEN" \
  -F "files=@$SCRIPT_DIR/laptop.jpg" \
  -F "files=@$SCRIPT_DIR/mouse.jpg" \
  -F "files=@$SCRIPT_DIR/keyboard.jpg" \
  -F "files=@$SCRIPT_DIR/monitor.jpg" \
  -F "files=@$SCRIPT_DIR/headphones.jpg" \
  -F "files=@$SCRIPT_DIR/webcam.jpg" \
  -F "files=@$SCRIPT_DIR/speaker.jpg" \
  -F "files=@$SCRIPT_DIR/tablet.jpg" \
  -F "files=@$SCRIPT_DIR/phone.jpg" \
  -F "files=@$SCRIPT_DIR/charger.jpg" \
  -F "metadata=$METADATA" | jq .

echo ""
echo "Upload complete!"
EOF

chmod +x "$OUTPUT_DIR/upload-test-products.sh"

# Summary
echo -e "\n${GREEN}========================================${NC}"
echo -e "${GREEN}Test images generated successfully!${NC}"
echo -e "${GREEN}========================================${NC}\n"

echo "Generated files:"
ls -lh "$OUTPUT_DIR"/*.jpg 2>/dev/null | awk '{print "  - " $9 " (" $5 ")"}'

echo -e "\nMetadata file:"
echo "  - $OUTPUT_DIR/metadata.json"

echo -e "\n${YELLOW}Usage:${NC}"
echo "1. Start the application"
echo "2. Register/login to get JWT token"
echo "3. Run upload script:"
echo "   cd $OUTPUT_DIR"
echo "   ./upload-test-products.sh <your-jwt-token>"

echo -e "\n${YELLOW}Or use curl directly:${NC}"
echo "   TOKEN=your-jwt-token"
echo "   cd $OUTPUT_DIR"
echo "   METADATA=\$(cat metadata.json | jq -c .)"
echo "   curl -X POST http://localhost:8080/api/v1/products/bulk-upload \\"
echo "     -H \"Authorization: Bearer \$TOKEN\" \\"
echo "     -F \"files=@laptop.jpg\" \\"
echo "     -F \"files=@mouse.jpg\" \\"
echo "     -F \"metadata=\$METADATA\""

echo ""
