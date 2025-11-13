package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.repository.ClassInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/class")
@CrossOrigin
public class ClassInfoController {
    @Autowired
    private ClassInfoRepository classInfoRepository;

    @GetMapping("/affiliations")
    public List<String> getAllAffiliations() {
        return classInfoRepository.findAllAffiliations();
    }

    @GetMapping("/professionals/{affiliation}")
    public List<String> getProfessionalsByAffiliation(@PathVariable String affiliation) {
        return classInfoRepository.findProfessionalsByAffiliation(affiliation);
    }

    @GetMapping("/classes/{affiliation}/{professional}")
    public List<String> getClassNames(
            @PathVariable String affiliation,
            @PathVariable String professional) {
        return classInfoRepository.findClassNamesByAffiliationAndProfessional(affiliation, professional);
    }
} 