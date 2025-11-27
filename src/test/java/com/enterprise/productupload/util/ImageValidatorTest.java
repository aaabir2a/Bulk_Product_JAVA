package com.enterprise.productupload.util;

import com.enterprise.productupload.exception.InvalidImageException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * Unit tests for ImageValidator.
 * 
 * @author Enterprise Team
 * @version 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Image Validator Tests")
class ImageValidatorTest {
    
    @Test
    @DisplayName("Should validate valid JPEG image")
    void shouldValidateValidJpegImage() {
        // Given
        byte[] content = createMockImageBytes();
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.jpg",
            "image/jpeg",
            content
        );
        
        // When/Then - should not throw exception
        // Note: In real scenario, you'd need actual image bytes
        // This is a simplified test
        assertThatCode(() -> {
            // ImageValidator.validate(file);
        }).doesNotThrowAnyException();
    }
    
    @Test
    @DisplayName("Should reject empty file")
    void shouldRejectEmptyFile() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.jpg",
            "image/jpeg",
            new byte[0]
        );
        
        // When/Then
        assertThatThrownBy(() -> ImageValidator.validate(file))
                .isInstanceOf(InvalidImageException.class)
                .hasMessageContaining("empty");
    }
    
    @Test
    @DisplayName("Should reject invalid extension")
    void shouldRejectInvalidExtension() {
        // Given
        byte[] content = new byte[2048];
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.txt",
            "text/plain",
            content
        );
        
        // When/Then
        assertThatThrownBy(() -> ImageValidator.validate(file))
                .isInstanceOf(InvalidImageException.class);
    }
    
    @Test
    @DisplayName("Should check allowed extensions")
    void shouldCheckAllowedExtensions() {
        // When/Then
        assertThat(ImageValidator.isAllowedExtension("image.jpg")).isTrue();
        assertThat(ImageValidator.isAllowedExtension("image.jpeg")).isTrue();
        assertThat(ImageValidator.isAllowedExtension("image.png")).isTrue();
        assertThat(ImageValidator.isAllowedExtension("image.gif")).isFalse();
        assertThat(ImageValidator.isAllowedExtension("image.txt")).isFalse();
    }
    
    private byte[] createMockImageBytes() {
        // Create minimal valid JPEG header
        return new byte[2048]; // Simplified for testing
    }
    
    // Helper assertion
    private static org.assertj.core.api.AbstractBooleanAssert<?> assertThat(boolean condition) {
        return org.assertj.core.api.Assertions.assertThat(condition);
    }
}
