package tn.esprit.utils;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import tn.esprit.entities.Animal;
import tn.esprit.entities.Soin;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class PDFGenerator {
    
    public static void generateAnimalReport(List<Animal> animals, String filePath) throws DocumentException, IOException {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();
        
        // Ajout du titre
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("Rapport des Animaux", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20f);
        document.add(title);
        
        // Création du tableau
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        
        // En-têtes du tableau
        String[] headers = {"Nom", "Espèce", "Âge", "État de Santé", "Nombre de Soins"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
        
        // Ajout des données
        for (Animal animal : animals) {
            table.addCell(animal.getName());
            table.addCell(animal.getSpecies().toString());
            table.addCell(String.valueOf(animal.getAge()));
            table.addCell(animal.getHealthStatus().toString());
            table.addCell(String.valueOf(animal.getSoins() != null ? animal.getSoins().size() : 0));
        }
        
        document.add(table);
        document.close();
    }
    
    public static void generateSoinsReport(Animal animal, List<Soin> soins, String filePath) throws DocumentException, IOException {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();
        
        // Ajout du titre
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("Rapport des Soins - " + animal.getName(), titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20f);
        document.add(title);
        
        // Informations de l'animal
        Font subtitleFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
        Paragraph animalInfo = new Paragraph("Informations de l'animal:", subtitleFont);
        animalInfo.setSpacingAfter(10f);
        document.add(animalInfo);
        
        document.add(new Paragraph("Espèce: " + animal.getSpecies().toString()));
        document.add(new Paragraph("Âge: " + animal.getAge()));
        document.add(new Paragraph("État de Santé: " + animal.getHealthStatus().toString()));
        document.add(new Paragraph("\n"));
        
        // Création du tableau des soins
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        
        // En-têtes du tableau
        String[] headers = {"Date", "Type de Soin", "Description"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
        
        // Ajout des données
        for (Soin soin : soins) {
            table.addCell(soin.getDate().toString());
            table.addCell(soin.getType());
            table.addCell(soin.getDescription());
        }
        
        document.add(table);
        document.close();
    }

    public static void generateGlobalReport(List<Animal> animals, List<Soin> soins, String filePath) throws DocumentException, IOException {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        // Add Sabeel logo at top right
        try {
            Image logo = Image.getInstance(PDFGenerator.class.getResource("/images/logosabeel.png"));
            logo.scaleToFit(100, 100);
            logo.setAlignment(Image.ALIGN_RIGHT | Image.TEXTWRAP);
            document.add(logo);
        } catch (Exception e) {
            // Logo is optional, continue if not found
        }

        // Title
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD, new BaseColor(34, 139, 34));
        Paragraph title = new Paragraph("Rapport Global - Sabeel", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20f);
        document.add(title);

        // Animals Table
        Font sectionFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, new BaseColor(34, 139, 34));
        document.add(new Paragraph("Liste des Animaux:", sectionFont));
        PdfPTable animalTable = new PdfPTable(5);
        animalTable.setWidthPercentage(100);
        String[] animalHeaders = {"Nom", "Espèce", "Âge", "État de Santé", "Nombre de Soins"};
        for (String header : animalHeaders) {
            PdfPCell cell = new PdfPCell(new Phrase(header));
            cell.setBackgroundColor(new BaseColor(144, 238, 144));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            animalTable.addCell(cell);
        }
        for (Animal animal : animals) {
            animalTable.addCell(animal.getName());
            animalTable.addCell(animal.getSpecies().toString());
            animalTable.addCell(String.valueOf(animal.getAge()));
            animalTable.addCell(animal.getHealthStatus().toString());
            animalTable.addCell(String.valueOf(animal.getSoins() != null ? animal.getSoins().size() : 0));
        }
        document.add(animalTable);
        document.add(new Paragraph("\n"));

        // Soins Table
        document.add(new Paragraph("Liste des Soins:", sectionFont));
        PdfPTable soinsTable = new PdfPTable(4);
        soinsTable.setWidthPercentage(100);
        String[] soinsHeaders = {"Animal", "Date", "Type de Soin", "Description"};
        for (String header : soinsHeaders) {
            PdfPCell cell = new PdfPCell(new Phrase(header));
            cell.setBackgroundColor(new BaseColor(144, 238, 144));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            soinsTable.addCell(cell);
        }
        for (Soin soin : soins) {
            soinsTable.addCell(soin.getAnimal() != null ? soin.getAnimal().getName() : "");
            soinsTable.addCell(soin.getDate() != null ? soin.getDate().toString() : "");
            soinsTable.addCell(soin.getType());
            soinsTable.addCell(soin.getDescription());
        }
        document.add(soinsTable);
        document.close();
    }
} 