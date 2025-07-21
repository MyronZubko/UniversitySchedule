package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.GroupTestDataFactory;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class GroupMapperTest {
    private static GroupMapper mapper;

    @BeforeAll
    static void  setUp(){
        mapper = Mappers.getMapper(GroupMapper.class);
    }


    @Test
    void toDto_WithValidGroup_ShouldMapFieldsCorrectly() {

        Group group = GroupTestDataFactory.createDefaultGroup();
        group.setId(40L);

        GroupViewDto groupDto = mapper.toGroupViewDto(group);

        assertThat(groupDto).isNotNull();
        assertThat(groupDto.id()).isEqualTo(40L);
        assertThat(groupDto.groupName()).isEqualTo("ZZ-11");
        assertThat(groupDto.teacherId()).isEqualTo(1L);
        assertThat(groupDto.departmentId()).isEqualTo(2L);

    }

    @Test
    void toDtoList_WithMultipleDepartments_ShouldReturnListOfDtos() {

        Group g1 = GroupTestDataFactory.createDefaultGroup();
        g1.setId(1L);
        Group g2 = GroupTestDataFactory.createDefaultGroup();
        g2.setId(2L);

        List<Group> groups = Arrays.asList(g1,g2);

        List<GroupViewDto> dtoList = mapper.toDtoList(groups);

        assertThat(dtoList).hasSize(2);
        assertThat(dtoList).extracting(GroupViewDto::id)
                .containsExactly(1L, 2L);

    }

    @Test
    void toDtoList_WithEmptyList_ShouldReturnEmptyList() {
        List<GroupViewDto> dtoList = mapper.toDtoList(Collections.emptyList());
        assertThat(dtoList).isEmpty();
    }

    @Test
    void toDtoPage_WithPageOfDepartments_ShouldReturnPageOfDtos() {
        Group group = GroupTestDataFactory.createDefaultGroup();
        group.setId(45L);
        Page<Group> page = new PageImpl<>(Collections.singletonList(group));

        Page<GroupViewDto> dtoPage = mapper.toDtoPage(page);

        assertThat(dtoPage).isNotNull();
        assertThat(dtoPage.getContent()).hasSize(1);
        GroupViewDto dto = dtoPage.getContent().get(0);
        assertThat(dto.id()).isEqualTo(45L);




    }
}
