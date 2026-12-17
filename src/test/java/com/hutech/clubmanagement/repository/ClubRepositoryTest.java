package com.hutech.clubmanagement.repository;

import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.ClubCategory;
import com.hutech.clubmanagement.entity.enums.ClubStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ClubRepositoryTest {

    @Autowired
    private ClubRepository clubRepository;

    @Autowired
    private ClubCategoryRepository categoryRepository;

    @Test
    void searchClubs_FiltersByKeywordAndCategory() {
        ClubCategory cat = categoryRepository.save(new ClubCategory("Công nghệ Test", "Mô tả", "bi-cpu"));

        Club club = new Club();
        club.setCode("TEST-IT");
        club.setName("CLB Kiểm thử Phần mềm");
        club.setShortDescription("Chuyên đề JUnit và Mockito");
        club.setCategory(cat);
        club.setStatus(ClubStatus.ACTIVE);
        clubRepository.save(club);

        Page<Club> result = clubRepository.searchClubs("Kiểm thử", cat.getId(), ClubStatus.ACTIVE, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getCode()).isEqualTo("TEST-IT");
    }
}
