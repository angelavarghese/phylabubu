package net.urumbu.phys_lab_ms.mapper;

import net.urumbu.phys_lab_ms.dto.ExperimentListDto;
import net.urumbu.phys_lab_ms.entity.ExperimentList;

public class ExperimentListMapper {
    public static ExperimentListDto mapToDto (ExperimentList experimentList) {
        if (experimentList == null) return null;
        return ExperimentListDto.builder()
                .expId(experimentList.getExpId())
                .expName(experimentList.getExpName())
                .videoLink(experimentList.getVideoLink())
                .apparatusList(experimentList.getApparatusList())
                .description(experimentList.getDescription())
                .expSet(experimentList.getExpSet())
                .build();
    }

    public static ExperimentList mapToEntity (ExperimentListDto experimentDto) {
        if (experimentDto == null) return null;
        return ExperimentList.builder()
                .expId(experimentDto.getExpId())
                .expName(experimentDto.getExpName())
                .videoLink(experimentDto.getVideoLink())
                .apparatusList(experimentDto.getApparatusList())
                .description(experimentDto.getDescription())
                .expSet(experimentDto.getExpSet())
                .build();
    }
}
