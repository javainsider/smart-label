// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.templates;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import net.javainsider.smartlabel.core.model.LabelTemplate;

class StarterTemplatesTest {

    @ParameterizedTest
    @EnumSource(StarterTemplates.class)
    void everyStarterTemplateLoads(StarterTemplates starter) {
        LabelTemplate t = starter.load();

        assertThat(t.id()).isEqualTo(starter.id());
        assertThat(t.fields()).isNotEmpty();
        assertThat(t.elements()).isNotEmpty();
        assertThat(t.elements()).allSatisfy(e ->
                assertThat(e.x() + e.width()).isLessThanOrEqualTo(t.page().width()));
    }
}
