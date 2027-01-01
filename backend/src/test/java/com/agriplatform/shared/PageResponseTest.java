package com.agriplatform.shared;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** docs/contracts.md, section 6: a list in memory is paged like one from the database. */
class PageResponseTest {

    @Test
    void aListIsCutIntoPages_andTheSizeIsCapped() {
        List<Integer> all = List.of(1, 2, 3, 4, 5);
        assertThat(PageResponse.fromList(all, 1, 2)).isEqualTo(new PageResponse<>(List.of(3, 4), 1, 2, 5));
        assertThat(PageResponse.fromList(all, 9, 2).items()).isEmpty();
        assertThat(PageResponse.fromList(all, 0, 500).size()).isEqualTo(50);
    }
}
