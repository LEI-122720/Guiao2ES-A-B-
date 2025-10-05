package iscte.ista;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class App {

    // ficheiros na classpath (src/main/resources/data)
    private static final String FIRSTNAMES_F = "/data/firstnames_f.json";
    private static final String FIRSTNAMES_M = "/data/firstnames_m.json";
    private static final String SURNAMES     = "/data/surnames.json";

    private static final String OUTPUT_CSV   = "students.csv";
    private static final int INITIAL_NUMBER  = 21000;

    public static void main(String[] args) throws Exception {
        Gson gson = new Gson();

        // -------- Parte 1: demonstração Gson (passo 7) --------
        Student johnStudent = new Student("John", 123456);
        String john = gson.toJson(johnStudent);
        System.out.println("JSON do John: " + john);

        String paul = "{\"name\":\"Paul\",\"number\":987654}";
        Student paulStudent = gson.fromJson(paul, Student.class);
        System.out.println("Objeto Paul: " + paulStudent);

        // -------- Parte 2: gerar CSV com nomes aleatórios --------
        int total = askInt("Quantos alunos quer gerar? ");

        List<String> female   = readListFromResource(gson, FIRSTNAMES_F);
        List<String> male     = readListFromResource(gson, FIRSTNAMES_M);
        List<String> surnames = readListFromResource(gson, SURNAMES);

        List<String> firstNames = new ArrayList<>(female.size() + male.size());
        firstNames.addAll(female);
        firstNames.addAll(male);

        Set<String> used = new HashSet<>();
        List<Student> students = new ArrayList<>();
        Random rnd = new Random();
        int num = INITIAL_NUMBER;

        while (students.size() < total) {
            String first = firstNames.get(rnd.nextInt(firstNames.size()));
            String last  = surnames.get(rnd.nextInt(surnames.size()));
            String full  = first + " " + last;
            if (used.add(full)) {
                students.add(new Student(full, num++));
            }
        }

        try (BufferedWriter w = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(OUTPUT_CSV), StandardCharsets.UTF_8))) {
            for (Student s : students) {
                w.write(s.toCSV());   // formato: number,name
                w.newLine();
            }
        }
        System.out.println("CSV gerado: " + new File(OUTPUT_CSV).getAbsolutePath());
    }

    private static List<String> readListFromResource(Gson gson, String resourcePath) throws IOException {
        try (InputStream is = App.class.getResourceAsStream(resourcePath)) {
            if (is == null) throw new FileNotFoundException("Recurso não encontrado: " + resourcePath);
            try (Reader r = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                Type t = new TypeToken<List<String>>() {}.getType();
                return gson.fromJson(r, t);
            }
        }
    }

    private static int askInt(String prompt) throws IOException {
        System.out.print(prompt);
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        while (true) {
            String line = br.readLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (Exception e) {
                System.out.print("Número inválido. Tente de novo: ");
            }
        }
    }
}
