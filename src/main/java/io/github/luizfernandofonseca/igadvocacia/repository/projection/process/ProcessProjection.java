package io.github.luizfernandofonseca.igadvocacia.repository.projection.process;

import io.github.luizfernandofonseca.igadvocacia.repository.projection.advocate.AdvocateSummary;

import java.util.List;

public interface ProcessProjection {

    Long getIdProcess();

    String getNumberProcess();

    String getCustomer();

    List<String> getOpposingParty();

    List<AdvocateSummary> getUserAdvocate();

    String getVara();

    String getDescription_process();

}
