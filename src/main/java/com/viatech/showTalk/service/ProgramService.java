package com.viatech.showTalk.service;

import com.viatech.showTalk.DTO.ProgramRequest;
import com.viatech.showTalk.DTO.ProgramResponse;
import com.viatech.showTalk.entites.Program;

import com.viatech.showTalk.entites.Role;
import com.viatech.showTalk.entites.Status;
import com.viatech.showTalk.entites.User;
import com.viatech.showTalk.exceptions.ProgramAlreadyExistsException;
import com.viatech.showTalk.exceptions.ProgramNotFoundException;
import com.viatech.showTalk.exceptions.UserNotFoundException;
import com.viatech.showTalk.repositories.ProgramRepository;
import com.viatech.showTalk.repositories.UserRepository;
import com.viatech.showTalk.utils.mapper.ProgramMapper;
import io.jsonwebtoken.Jwt;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
public class ProgramService {



    private final ProgramRepository programRepository;
    private final ProgramMapper programMapper;
    private final UserRepository userRepository;

    public ProgramService(ProgramRepository programRepository, ProgramMapper programMapper, UserRepository userRepository) {
        this.programRepository = programRepository;
        this.programMapper = programMapper;
        this.userRepository = userRepository;
    }


    @Transactional

    public ProgramResponse createProgram(ProgramRequest request , Long moderatorId)  {


        if (!request.endTime().isAfter(request.startTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time"
            );
        }

        if(programRepository.existsByTitle(request.title())){
            throw new ProgramAlreadyExistsException("A program with this title already exists");
        }

        User moderator = (User) userRepository
                .findByIdAndRole(moderatorId, Role.MODERATOR)
                .orElseThrow(() ->
                        new UserNotFoundException("Moderator not found"));




        Program program = new Program();
        program.setTitle(request.title());
        program.setDescription(request.description());
        program.setStartTime(request.startTime());
        program.setEndTime(request.endTime());
        program.setCategory(request.category());
        //program.setImageUrl(request.imageUrl());
        program.setModerator(moderator);

       programRepository.save(program);




        return  programMapper.programToResponse(program);



    }




    @Transactional
    public Page<ProgramResponse> getPrograms(Pageable pageable) {

        Page<Program> programs = programRepository.findAll(pageable);

        List<ProgramResponse> responses = new ArrayList<>();

        for (Program program : programs.getContent()) {
            ProgramResponse response =
                    programMapper.programToResponse(program);

            responses.add(response);
        }

        //PageImpl wraps the list into a page
        return new PageImpl<>(
                responses,
                pageable,
                programs.getTotalElements()
        );
    }





    @Transactional
    public ProgramResponse getProgram(Long id) {

        Optional<Program> result = programRepository.findById(id);

        if (result.isEmpty()) {
            throw new ProgramNotFoundException("Program not found");
        }

        Program program = result.get();




        return  programMapper.programToResponse(program);
    }


    @Transactional
    public Page<ProgramResponse> searchProgramsByStatus(Status status, Pageable pageable) {

        Instant now = Instant.now();
        Page<Program> programs;

        if (status == null) {
            programs = programRepository.findAll(pageable);

        } else if (status == Status.UPCOMING) {
            programs = programRepository.findByStartTimeAfter(now, pageable);

        } else if (status == Status.LIVE) {
            programs = programRepository
                    .findByStartTimeLessThanEqualAndEndTimeGreaterThan(now,now,pageable);

        } else {
            programs = programRepository
                    .findByEndTimeLessThanEqual(now,pageable);
        }

        List<ProgramResponse> responses = new ArrayList<>();

        for (Program program : programs.getContent()) {
            ProgramResponse response =
                    programMapper.programToResponse(program);

            responses.add(response);
        }

        return new PageImpl<>(
                responses,
                pageable,
                programs.getTotalElements()
        );
    }



/* TODO:
    DO NOT FORGET TO MAKE AN UPDATE TO THE MIGRATION TO PUT THE TITLE UNIQUE,
    BECAUSE SERVICE DOES NOT GUARANTEE UNIQUENESS AND IF TWO REQUESTS WANT THE SAME TITLE AT THE SAME TIME AND THERE IS NOT DB CONSTRAINT THAN BOTH WILL SUCCEED.
*/


    @Transactional

    public ProgramResponse updateProgram(Long id, ProgramRequest request, Long moderatorId) {
        Optional<Program> result = programRepository.findById(id);

        User moderator = userRepository.findById(moderatorId).get();



        if (result.isEmpty()) {
            throw new ProgramNotFoundException("Program not found");
        }



        if(!moderator.getPrograms().contains(result)){
            throw new ProgramNotFoundException("Program not found");
        }

        if (!request.endTime().isAfter(request.startTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }


        // Exclude this program so keeping its current title is allowed.
        if (programRepository.existsByTitleAndIdNot(request.title(), id)) {
            throw new ProgramAlreadyExistsException("A program with this title already exists");
        }

        Program program = result.get();
        program.setTitle(request.title());
        program.setCategory(request.category());
        program.setDescription(request.description());
        program.setStartTime(request.startTime());
        // program.setImageUrl(request.imageUrl());
        program.setEndTime(request.endTime());

        program = programRepository.save(program);

        return programMapper.programToResponse(program);
    }




    @Transactional
    public void deleteProgram(Long id, Long moderatorId) {
        Optional<Program> result = programRepository.findById(id);


        User moderator = userRepository.findById(moderatorId).get();

        if (result.isEmpty()) {
            throw new ProgramNotFoundException("Program not found");
        }

        if(!moderator.getPrograms().contains(result)){
            throw new ProgramNotFoundException("Program not found");
        }


        programRepository.delete(result.get());
    }



}
