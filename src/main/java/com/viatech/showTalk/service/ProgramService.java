package com.viatech.showTalk.service;

import com.viatech.showTalk.DTO.ProgramRequest;
import com.viatech.showTalk.DTO.ProgramResponse;
import com.viatech.showTalk.entites.Program;

import com.viatech.showTalk.entites.Status;
import com.viatech.showTalk.entites.User;
import com.viatech.showTalk.exceptions.ProgramAlreadyExistsException;
import com.viatech.showTalk.exceptions.ProgramNotFoundException;
import com.viatech.showTalk.exceptions.UserNotFoundException;
import com.viatech.showTalk.repositories.ProgramRepository;
import com.viatech.showTalk.repositories.UserRepository;
import com.viatech.showTalk.utils.mapper.ProgramMapper;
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
    // JWT stores ROLE_MODERATOR in the scope claim. Spring Security default JWT converter adds the prefix SCOPE_, so the resulting authority is SCOPE_ROLE_MODERATOR
    @PreAuthorize("hasAuthority('SCOPE_ROLE_MODERATOR')")   //You dont need 2 PreAuthorizes delete this one since one is in the Controller
    public ProgramResponse createProgram(ProgramRequest request , Long moderatorId)  {


        if (!request.endTime().isAfter(request.startTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time"
            );
        }

        if(programRepository.existsByTitle(request.title())){
            throw new ProgramAlreadyExistsException("A program with this title already exists");
        }

        User moderator = userRepository.findById(moderatorId)    //this only check is there is a user not a moderator
                                                                // so even if there was user with this id but not a moderator it could create a Program
                .orElseThrow(() ->
                        new UserNotFoundException("Moderator not found"));




        Program program = new Program();
        program.setTitle(request.title());
        program.setDescription(request.description());
        program.setStartTime(request.startTime());
        program.setEndTime(request.endTime());
        program.setCategory(request.category());
        program.setModerator(moderator);

        program = programRepository.save(program);   //you can just do programRepository.save(program)

        ProgramResponse programToResponse = programMapper.programToResponse(program);


        return programToResponse;    //No need to create A program response object to then return it you can just return programMapper to program ....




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

        ProgramResponse response =
                programMapper.programToResponse(program);

        return response;   //same here dont need to create object and return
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
    @PreAuthorize("hasAuthority('SCOPE_ROLE_MODERATOR')")
    public ProgramResponse updateProgram(Long id, ProgramRequest request) {
        Optional<Program> result = programRepository.findById(id);

        if (result.isEmpty()) {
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
        program.setEndTime(request.endTime());

        program = programRepository.save(program);
        ProgramResponse response = programMapper.programToResponse(program);
        return response;   //same here
    }




    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_ROLE_MODERATOR')")
    public void deleteProgram(Long id) {
        Optional<Program> result = programRepository.findById(id);
        if (result.isEmpty()) {
            throw new ProgramNotFoundException("Program not found");
        }
        programRepository.delete(result.get());
    }



}
