package fr.grouped.projet_assurance.dao;

import fr.grouped.projet_assurance.model.TypeAssurance;
import java.util.List;

public interface TypeAssuranceDAO extends GenericDAO<TypeAssurance, Integer> {

    java.util.List<TypeAssurance> findAllAvecGaranties();

}