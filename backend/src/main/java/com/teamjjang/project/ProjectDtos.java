package com.teamjjang.project;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class ProjectDtos {
    private ProjectDtos() {}
    public record Create(@NotBlank @Size(max = 100) String name, @NotNull @Size(max = 2000) String description, @NotNull @FutureOrPresent LocalDate deadline, ProjectType type) {}
    public record Update(@NotBlank @Size(max=100) String name, @NotNull @Size(max=2000) String description){}
    /** 숫자나 시각이 섞인 값은 받지 않는다. 지난 날짜인지는 한국 시간으로 서비스에서 확인한다. */
    public record ChangeDeadline(@NotNull @JsonFormat(lenient = OptBoolean.FALSE) LocalDate deadline) {}
    public record View(Long id, String name, String description, LocalDate deadline, ProjectType type) {
        public static View from(Project project) {
            return new View(project.getId(), project.getName(), project.getDescription(), project.getDeadline(), project.getType());
        }
    }
}
