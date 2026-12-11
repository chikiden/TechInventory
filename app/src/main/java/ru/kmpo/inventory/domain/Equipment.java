package ru.kmpo.inventory.domain;

public class Equipment {
    public String id, inventory, name, category, location, responsible, status, notes;
    public long updated;
    public byte[] photo;
    public Equipment(String id, String inventory, String name, String category, String location,
                     String responsible, String status, String notes, long updated, byte[] photo) {
        this.id=id; this.inventory=inventory; this.name=name; this.category=category;
        this.location=location; this.responsible=responsible; this.status=status;
        this.notes=notes; this.updated=updated; this.photo=photo;
    }
}
