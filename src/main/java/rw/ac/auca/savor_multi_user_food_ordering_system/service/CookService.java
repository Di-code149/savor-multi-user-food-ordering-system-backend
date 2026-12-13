package rw.ac.auca.savor_multi_user_food_ordering_system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rw.ac.auca.savor_multi_user_food_ordering_system.model.Cook;
import rw.ac.auca.savor_multi_user_food_ordering_system.model.KitchenStation;
import rw.ac.auca.savor_multi_user_food_ordering_system.model.MenuSection;
import rw.ac.auca.savor_multi_user_food_ordering_system.repository.CookRepository;
import rw.ac.auca.savor_multi_user_food_ordering_system.repository.KitchenStationRepository;
import rw.ac.auca.savor_multi_user_food_ordering_system.repository.MenuSectionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CookService {

    @Autowired
    private CookRepository cookRepository;

    @Autowired
    private KitchenStationRepository kitchenStationRepository;

    @Autowired
    private MenuSectionRepository menuSectionRepository;

    public String save(Cook cook) {
        if (cook.getKitchenStation() != null && cook.getKitchenStation().getId() != null) {
            KitchenStation station = kitchenStationRepository.findKitchenStationById(cook.getKitchenStation().getId());
            if (station != null) {
                cook.setKitchenStation(station);
            }
        }
        if (cook.getMenuSections() != null && !cook.getMenuSections().isEmpty()) {
            List<MenuSection> managedSections = new ArrayList<>();
            for (MenuSection ms : cook.getMenuSections()) {
                if (ms.getId() != null) {
                    MenuSection found = menuSectionRepository.findMenuSectionById(ms.getId());
                    if (found != null) {
                        managedSections.add(found);
                    }
                }
            }
            cook.setMenuSections(managedSections);
        }
        cookRepository.save(cook);
        return "Cook saved successfully";
    }

    public List<Cook> getAll() {
        return cookRepository.findAll();
    }

    public Cook getById(UUID id) {
        return cookRepository.findCookById(id);
    }

    public String update(UUID id, Cook updated) {
        Cook cook = cookRepository.findCookById(id);
        if (cook == null) {
            return "The cook with that id does not exist";
        }
        cook.setFirstName(updated.getFirstName());
        cook.setLastName(updated.getLastName());
        cook.setPhone(updated.getPhone());

        if (updated.getKitchenStation() != null && updated.getKitchenStation().getId() != null) {
            KitchenStation station = kitchenStationRepository.findKitchenStationById(updated.getKitchenStation().getId());
            if (station != null) {
                cook.setKitchenStation(station);
            }
        } else if (updated.getKitchenStation() == null) {
            cook.setKitchenStation(null);
        }

        if (updated.getMenuSections() != null) {
            List<MenuSection> managedSections = new ArrayList<>();
            for (MenuSection ms : updated.getMenuSections()) {
                if (ms.getId() != null) {
                    MenuSection found = menuSectionRepository.findMenuSectionById(ms.getId());
                    if (found != null) {
                        managedSections.add(found);
                    }
                }
            }
            cook.setMenuSections(managedSections);
        }

        cookRepository.save(cook);
        return "Cook updated successfully";
    }

    public String delete(UUID id) {
        Cook existing = cookRepository.findCookById(id);
        if (existing == null) {
            return "The cook with that id does not exist";
        }
        cookRepository.delete(existing);
        return "Cook deleted successfully";
    }

    public List<Cook> getByMenuSection(String name) {
        return cookRepository.findCooksByMenuSectionName(name);
    }

    // cook owns the relationship, so i add the section to the cook's list and save the cook
    public String addMenuSection(UUID cookId, UUID menuSectionId) {
        Cook cook = cookRepository.findCookById(cookId);
        if (cook == null) {
            return "The cook with that id does not exist";
        }
        MenuSection section = menuSectionRepository.findMenuSectionById(menuSectionId);
        if (section == null) {
            return "That menu section does not exist";
        }
        boolean alreadyHas = false;
        for (MenuSection ms : cook.getMenuSections()) {
            if (ms.getId().equals(menuSectionId)) {
                alreadyHas = true;
                break;
            }
        }
        if (alreadyHas) {
            return "The cook already has that menu section";
        }
        cook.getMenuSections().add(section);
        cookRepository.save(cook);
        return "Menu section added to the cook";
    }

    // check the station exists and is free before moving the cook to it
    public String changeKitchenStation(UUID cookId, int stationNumber) {
        Cook cook = cookRepository.findCookById(cookId);
        if (cook == null) {
            return "The cook with that id does not exist";
        }
        KitchenStation targetStation = kitchenStationRepository.findByStationNumber(stationNumber);
        if (targetStation == null) {
            return "The kitchen station with that stationNumber does not exist";
        }
        if (cook.getKitchenStation() != null
                && cook.getKitchenStation().getId().equals(targetStation.getId())) {
            return "Kitchen station changed successfully";
        }
        if (cookRepository.existsByKitchenStation(targetStation)) {
            return "That kitchen station is taken by another cook";
        }
        cook.setKitchenStation(targetStation);
        cookRepository.save(cook);
        return "Kitchen station changed successfully";
    }
}
