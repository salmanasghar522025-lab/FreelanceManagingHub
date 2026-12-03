package com.freelance.service;

import com.freelance.exception.DuplicateRecordException;
import com.freelance.exception.InvalidInputException;
import com.freelance.exception.RecordNotFoundException;
import com.freelance.model.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FreelanceService implements Manageable<Project> {
    private static final String DATA_DIR = "data";
    private static final String DATA_FILE = DATA_DIR + File.separator + "freelance_data.dat";

    private List<Client> clients;
    private List<Project> projects;
    private Freelancer owner;

    public FreelanceService() {
        this.clients = new ArrayList<>();
        this.projects = new ArrayList<>();
        loadFromFile();
    }

    public Freelancer getOwner() {
        return owner;
    }

    public void updateOwner(Freelancer owner) {
        this.owner = owner;
        saveToFile();
    }

    // ---------- Client CRUD ----------
    public void addClient(Client client) throws DuplicateRecordException {
        for (Client c : clients) {
            if (c.getId().equalsIgnoreCase(client.getId())) {
                throw new DuplicateRecordException("Client ID '" + client.getId() + "' already exists.");
            }
        }
        clients.add(client);
        saveToFile();
    }

    public List<Client> getAllClients() {
        return new ArrayList<>(clients);
    }

    public Client findClientById(String clientId) throws RecordNotFoundException {
        for (Client c : clients) {
            if (c.getId().equalsIgnoreCase(clientId)) {
                return c;
            }
        }
        throw new RecordNotFoundException("Client not found: " + clientId);
    }

    public void updateClient(Client updated) throws RecordNotFoundException {
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getId().equalsIgnoreCase(updated.getId())) {
                clients.set(i, updated);
                saveToFile();
                return;
            }
        }
        throw new RecordNotFoundException("Client not found: " + updated.getId());
    }

    public void deleteClient(String clientId) throws RecordNotFoundException, InvalidInputException {
        for (Project p : projects) {
            if (p.getClientId().equalsIgnoreCase(clientId)) {
                throw new InvalidInputException("Cannot delete client '" + clientId + "' because they have active projects.");
            }
        }
        boolean removed = clients.removeIf(c -> c.getId().equalsIgnoreCase(clientId));
        if (!removed) {
            throw new RecordNotFoundException("Client not found: " + clientId);
        }
        saveToFile();
    }

    public List<Client> searchClients(String keyword) {
        List<Client> result = new ArrayList<>();
        for (Client c : clients) {
            if (c.matchesQuery(keyword)) {
                result.add(c);
            }
        }
        return result;
    }

    public int countProjectsForClient(String clientId) {
        int count = 0;
        for (Project p : projects) {
            if (p.getClientId().equalsIgnoreCase(clientId)) {
                count++;
            }
        }
        return count;
    }

    // ---------- Project CRUD (implements Manageable<Project>) ----------
    @Override
    public void addRecord(Project project) throws DuplicateRecordException {
        for (Project p : projects) {
            if (p.getProjectId().equalsIgnoreCase(project.getProjectId())) {
                throw new DuplicateRecordException("Project ID '" + project.getProjectId() + "' already exists.");
            }
        }
        projects.add(project);
        saveToFile();
    }

    @Override
    public List<Project> getAllRecords() {
        return new ArrayList<>(projects);
    }

    public Project findProjectById(String projectId) throws RecordNotFoundException {
        for (Project p : projects) {
            if (p.getProjectId().equalsIgnoreCase(projectId)) {
                return p;
            }
        }
        throw new RecordNotFoundException("Project not found: " + projectId);
    }

    @Override
    public void updateRecord(Project updated) throws RecordNotFoundException {
        for (int i = 0; i < projects.size(); i++) {
            if (projects.get(i).getProjectId().equalsIgnoreCase(updated.getProjectId())) {
                projects.set(i, updated);
                saveToFile();
                return;
            }
        }
        throw new RecordNotFoundException("Project not found: " + updated.getProjectId());
    }

    @Override
    public void deleteRecord(String projectId) throws RecordNotFoundException {
        boolean removed = projects.removeIf(p -> p.getProjectId().equalsIgnoreCase(projectId));
        if (!removed) {
            throw new RecordNotFoundException("Project not found: " + projectId);
        }
        saveToFile();
    }

    @Override
    public List<Project> searchRecords(String keyword) {
        List<Project> result = new ArrayList<>();
        for (Project p : projects) {
            if (p.matchesQuery(keyword)) {
                result.add(p);
            }
        }
        return result;
    }

    public void cycleProjectStatus(String projectId) throws RecordNotFoundException {
        Project p = findProjectById(projectId);
        p.cycleStatus();
        saveToFile();
    }

    // ---------- Analytics ----------
    public double getTotalEarned() {
        double total = 0;
        for (Project p : projects) {
            if (Project.STATUS_PAID.equals(p.getStatus())) {
                total += p.calculateInvoiceAmount();
            }
        }
        return total;
    }

    public double getTotalPending() {
        double total = 0;
        for (Project p : projects) {
            if (!Project.STATUS_PAID.equals(p.getStatus())) {
                total += p.calculateInvoiceAmount();
            }
        }
        return total;
    }

    // ---------- File Handling ----------
    public String exportInvoiceToTextFile(Project project) throws IOException {
        File dir = new File("invoices");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String filePath = "invoices" + File.separator + project.getProjectId() + "_invoice.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(project.generateInvoiceText());
        }
        return filePath;
    }

    public void saveToFile() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(owner);
            oos.writeObject(clients);
            oos.writeObject(projects);
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            seedSampleData();
            saveToFile();
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            owner = (Freelancer) ois.readObject();
            clients = (List<Client>) ois.readObject();
            projects = (List<Project>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not load existing data, initializing sample data: " + e.getMessage());
            seedSampleData();
        }
    }

    public void resetSampleData() {
        clients.clear();
        projects.clear();
        seedSampleData();
        saveToFile();
    }

    private void seedSampleData() {
        try {
            owner = new Freelancer("F01", "Alex Rivera", "alex.rivera@devmail.com", "0300-1234567", "Full-Stack Java & UI Developer");

            Client c1 = new Client("C101", "Sara Ahmed", "Crescent Tech", "sara@crescenttech.com", "0312-9876543");
            Client c2 = new Client("C102", "Bilal Khan", "Indus Logistics", "bilal@induslog.pk", "0333-4567890");
            Client c3 = new Client("C103", "Ayesha Noor", "PixelCraft Studio", "ayesha@pixelcraft.io", "0321-7778899");
            clients.add(c1);
            clients.add(c2);
            clients.add(c3);

            projects.add(new HourlyProject("P201", "Inventory API Integration", "C101", Project.STATUS_IN_PROGRESS, 35.0, 24.5));
            projects.add(new FixedPriceProject("P202", "Company Landing Portal", "C103", Project.STATUS_PAID, 850.0, 50.0));
            projects.add(new MilestoneProject("P203", "Fleet Dispatch Dashboard", "C102", Project.STATUS_COMPLETED, 4, 3, 300.0));
        } catch (InvalidInputException e) {
            System.err.println("Error seeding sample data: " + e.getMessage());
        }
    }
}
