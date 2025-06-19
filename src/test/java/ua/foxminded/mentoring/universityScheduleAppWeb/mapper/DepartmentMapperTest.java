package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.DepartmentTestDataFactory;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class DepartmentMapperTest {

    private static DepartmentMapper mapper;

    @BeforeAll
    static void setup() {
        mapper = Mappers.getMapper(DepartmentMapper.class);
    }

    @Test
    void toDto_WithValidDepartment_ShouldMapFieldsCorrectly() {

        Department dept = DepartmentTestDataFactory.createDefaultDepartment();
        dept.setId(42L);

        DepartmentViewDto dto = mapper.toDto(dept);

        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(42L);
        assertThat(dto.departmentName())
                .isEqualTo("Computer Science");
        assertThat(dto.departmentDescription())
                .isEqualTo("Computer Science department description");
    }

    @Test
    void toDtoList_WithMultipleDepartments_ShouldReturnListOfDtos() {

        Department d1 = DepartmentTestDataFactory.createDefaultDepartment();
        d1.setId(1L);
        Department d2 = DepartmentTestDataFactory.createDefaultDepartment();
        d2.setId(2L);
        List<Department> list = Arrays.asList(d1, d2);

        List<DepartmentViewDto> dtos = mapper.toDtoList(list);

        assertThat(dtos).hasSize(2);
        assertThat(dtos).extracting(DepartmentViewDto::id)
                .containsExactly(1L, 2L);
        assertThat(dtos).allSatisfy(dto -> {
            assertThat(dto.departmentName())
                    .isEqualTo("Computer Science");
        });
    }

    @Test
    void toDtoList_WithEmptyList_ShouldReturnEmptyList() {
        List<DepartmentViewDto> dtos = mapper.toDtoList(Collections.emptyList());
        assertThat(dtos).isEmpty();
    }

    @Test
    void toDtoPage_WithPageOfDepartments_ShouldReturnPageOfDtos() {

        Department dept = DepartmentTestDataFactory.createDefaultDepartment();
        dept.setId(99L);
        Page<Department> page = new PageImpl<>(Collections.singletonList(dept));

        Page<DepartmentViewDto> dtoPage = mapper.toDtoPage(page);

        assertThat(dtoPage).isNotNull();
        assertThat(dtoPage.getContent()).hasSize(1);
        DepartmentViewDto dto = dtoPage.getContent().get(0);
        assertThat(dto.id()).isEqualTo(99L);
        assertThat(dto.departmentName())
                .isEqualTo("Computer Science");
    }
}
