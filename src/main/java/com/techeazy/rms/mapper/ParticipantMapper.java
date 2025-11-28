package com.techeazy.rms.mapper;


import com.techeazy.rms.dto.ParticipantDto;
import com.techeazy.rms.model.Participant;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface ParticipantMapper {
    ParticipantMapper INSTANCE = Mappers.getMapper(ParticipantMapper.class);
    ParticipantDto participantToParticipantDto(Participant participant);
    List<ParticipantDto> participantToParticipantDto(List<Participant> participants);
}
