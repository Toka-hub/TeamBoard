package hu.nye.teamboard.controller;

import hu.nye.teamboard.model.Allapot;

public class ApiDtos {
    public record UjProjekt(String nev) {}
    public record UjFelhasznalo(String nev, String email) {}
    public record TagHozzaadasKeres(Long felhasznaloId) {}
    public record UjFeladat(String cim, String leiras) {}
    public record AllapotModositasKeres(Allapot allapot) {}
    public record FelelosBeallitasKeres(Long felhasznaloId) {}
    public record HibaValasz(String hiba) {}
}
