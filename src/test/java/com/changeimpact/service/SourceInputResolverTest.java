package com.changeimpact.service;

import com.changeimpact.api.dto.AnalyzeRequest;
import com.changeimpact.config.ChangeImpactProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SourceInputResolverTest {

    @TempDir
    Path tempDir;

    @Test
    void resolvesInlineDiffWithDefaultLabel() {
        SourceInputResolver resolver = new SourceInputResolver(new ChangeImpactProperties(tempDir, 1000));

        SourceInput input = resolver.resolve(new AnalyzeRequest(null, "- a\n+ b", null, null, null));

        assertThat(input.label()).isEqualTo("inline-diff");
        assertThat(input.sourceType()).isEqualTo("DIFF");
        assertThat(input.content()).isEqualTo("- a\n+ b");
    }

    @Test
    void readsFileInsideAllowedBaseDir() throws IOException {
        Path sample = tempDir.resolve("Sample.java");
        Files.writeString(sample, "class Sample {}");
        SourceInputResolver resolver = new SourceInputResolver(new ChangeImpactProperties(tempDir, 1000));

        SourceInput input = resolver.resolve(new AnalyzeRequest(null, null, null, "Sample.java", "review"));

        assertThat(input.sourceType()).isEqualTo("LOCAL_FILE");
        assertThat(input.label()).isEqualTo("Sample.java");
        assertThat(input.content()).isEqualTo("class Sample {}");
        assertThat(input.context()).isEqualTo("review");
    }

    @Test
    void blocksPathTraversalOutsideAllowedBaseDir() {
        SourceInputResolver resolver = new SourceInputResolver(new ChangeImpactProperties(tempDir, 1000));

        assertThatThrownBy(() -> resolver.resolve(new AnalyzeRequest(null, null, null, "../secret.txt", null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("allowed-base-dir");
    }

    @Test
    void enforcesMaxInputCharsCap() {
        SourceInputResolver resolver = new SourceInputResolver(new ChangeImpactProperties(tempDir, 10));

        assertThatThrownBy(() -> resolver.resolve(new AnalyzeRequest(null, null, "0123456789ABCDEF", null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maxInputChars");
    }
}
