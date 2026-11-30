package com.university.iam.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/university")
public class UniversityController {

    // Журнал деректері (Оқытушы баға қойғанда жаңарып отырады)
    private static final List<Map<String, Object>> JOURNAL_DATA = new ArrayList<>(List.of(
            new HashMap<>(Map.of("id", 1, "student", "Мадаминов Мердан", "group", "ИС-24-1К", "subject", "Java Spring Boot бағдарламалау", "rk1", 92, "rk2", 95, "exam", 94, "total", "A (94%)")),
            new HashMap<>(Map.of("id", 2, "student", "Аржаев Огузхан", "group", "ИС-24-1К", "subject", "Java Spring Boot бағдарламалау", "rk1", 88, "rk2", 90, "exam", 91, "total", "A- (90%)")),
            new HashMap<>(Map.of("id", 3, "student", "Әлиев Сердарбек", "group", "ИС-24-2К", "subject", "Компьютерлік жүйелер қауіпсіздігі", "rk1", 85, "rk2", 87, "exam", 86, "total", "B+ (86%)"))
    ));

    // 1. Рөлге байланысты профиль және жүргізетін пәндері
    @GetMapping("/profile-info")
    public ResponseEntity<?> getProfileInfo(Authentication auth) {
        String role = auth.getAuthorities().toString();

        if (role.contains("ROLE_TEACHER")) {
            return ResponseEntity.ok(Map.of(
                    "fullName", auth.getName(),
                    "roleName", "Оқытушы (ROLE_TEACHER)",
                    "department", "Ақпараттық жүйелер және киберқауіпсіздік кафедрасы",
                    "position", "Аға оқытушы, PhD",
                    "subjects", List.of("Java Spring Boot бағдарламалау", "Компьютерлік жүйелер қауіпсіздігі", "Веб-технологиялар және REST API"),
                    "assignedRooms", "215-аудитория (IT-орталық), 304-аудитория (Бас корпус)"
            ));
        } else if (role.contains("ROLE_ADMIN")) {
            return ResponseEntity.ok(Map.of(
                    "fullName", auth.getName(),
                    "roleName", "Жүйе әкімшісі (ROLE_ADMIN)",
                    "department", "IT-инфрақұрылым және IAM басқару бөлімі",
                    "position", "Бас әкімші",
                    "accessLevel", "Толық қолжетімділік (Барлық рөлдер мен базаны басқару)"
            ));
        } else {
            return ResponseEntity.ok(Map.of(
                    "fullName", auth.getName(),
                    "roleName", "Студент (ROLE_STUDENT)",
                    "faculty", "Ақпараттық технологиялар және инженерия",
                    "group", "ИС-24-1К",
                    "course", "2-курс",
                    "gpa", "3.75"
            ));
        }
    }

    // 2. Рөлге байланысты Сабақ кестесі (Оқытушының дәріс кестесі / Студенттің сабақ кестесі)
    @GetMapping("/schedule")
    public ResponseEntity<?> getSchedule(Authentication auth) {
        String role = auth.getAuthorities().toString();
        String userName = auth.getName();

        if (role.contains("ROLE_TEACHER")) {
            return ResponseEntity.ok(List.of(
                    Map.of("day", "Дүйсенбі", "time", "09:00 - 10:20", "subject", "Компьютерлік жүйелер қауіпсіздігі (Дәріс)", "room", "304-ауд. (Бас корпус)", "group", "ИС-24-1К, ИС-24-2К"),
                    Map.of("day", "Сейсенбі", "time", "10:30 - 11:50", "subject", "Java Spring Boot бағдарламалау (Практика)", "room", "215-ауд. (IT-орталық)", "group", "ИС-24-1К"),
                    Map.of("day", "Бейсенбі", "time", "14:00 - 15:20", "subject", "Веб-технологиялар және REST API (Зертхана)", "room", "108-ауд. (Зертхана)", "group", "ИС-24-2К")
            ));
        } else {
            return ResponseEntity.ok(List.of(
                    Map.of("day", "Дүйсенбі", "time", "09:00 - 10:20", "subject", "Компьютерлік жүйелер қауіпсіздігі", "room", "304-ауд. (Бас корпус)", "teacher", "Ахметов Б.Қ."),
                    Map.of("day", "Сейсенбі", "time", "10:30 - 11:50", "subject", "Java Spring Boot бағдарламалау", "room", "215-ауд. (IT-орталық)", "teacher", "Серіков Д.М."),
                    Map.of("day", "Сәрсенбі", "time", "12:00 - 13:20", "subject", "Дерекқорларды басқару жүйелері", "room", "401-ауд. (2-корпус)", "teacher", "Омарова А.Т.")
            ));
        }
    }

    // 3. Электронды журнал (Оқу)
    @GetMapping("/journal")
    public ResponseEntity<?> getJournal() {
        return ResponseEntity.ok(JOURNAL_DATA);
    }

    // 4. Оқытушының студентке жаңа баға қоюы (POST /api/university/journal/add)
    @PostMapping("/journal/add")
    public ResponseEntity<?> addGrade(@RequestBody Map<String, Object> req, Authentication auth) {
        if (!auth.getAuthorities().toString().contains("ROLE_TEACHER") && !auth.getAuthorities().toString().contains("ROLE_ADMIN")) {
            return ResponseEntity.status(403).body(Map.of("message", "Тек оқытушы ғана баға қоя алады!"));
        }
        int rk1 = Integer.parseInt(req.get("rk1").toString());
        int rk2 = Integer.parseInt(req.get("rk2").toString());
        int exam = Integer.parseInt(req.get("exam").toString());
        int avg = (int) Math.round((rk1 * 0.3) + (rk2 * 0.3) + (exam * 0.4));
        String letter = avg >= 90 ? "A" : (avg >= 80 ? "B" : (avg >= 70 ? "C" : "F"));

        Map<String, Object> newEntry = new HashMap<>();
        newEntry.put("id", JOURNAL_DATA.size() + 1);
        newEntry.put("student", req.get("student"));
        newEntry.put("group", req.get("group"));
        newEntry.put("subject", req.get("subject"));
        newEntry.put("rk1", rk1);
        newEntry.put("rk2", rk2);
        newEntry.put("exam", exam);
        newEntry.put("total", letter + " (" + avg + "%)");

        JOURNAL_DATA.add(newEntry);
        return ResponseEntity.ok(Map.of("message", "Баға журналға сәтті енгізілді!"));
    }

    // 5. Аудиториялар тізімі (Оқытушыға бекітілген дәріс аудиториялары)
    @GetMapping("/rooms")
    public ResponseEntity<?> getRooms(Authentication auth) {
        boolean isTeacher = auth.getAuthorities().toString().contains("ROLE_TEACHER");
        if (isTeacher) {
            return ResponseEntity.ok(List.of(
                    Map.of("room", "304-аудитория", "building", "Бас корпус", "type", "Дәріс залы (80 орын)", "subject", "Компьютерлік жүйелер қауіпсіздігі", "status", "Сізге бекітілген (Дүйсенбі 09:00)"),
                    Map.of("room", "215-аудитория", "building", "IT-орталық", "type", "Компьютерлік класс (25 орын)", "subject", "Java Spring Boot бағдарламалау", "status", "Сізге бекітілген (Сейсенбі 10:30)"),
                    Map.of("room", "108-аудитория", "building", "Бас корпус", "type", "Зертханалық кабинет", "subject", "Веб-технологиялар және REST API", "status", "Сізге бекітілген (Бейсенбі 14:00)")
            ));
        }
        return ResponseEntity.ok(List.of(
                Map.of("room", "108-аудитория", "building", "Бас корпус", "type", "Компьютерлік зертхана", "subject", "Барлық IT пәндер", "status", "Бос емес"),
                Map.of("room", "215-аудитория", "building", "IT-орталық", "type", "Дәріс залы", "subject", "Бағдарламалау", "status", "Бос"),
                Map.of("room", "304-аудитория", "building", "Бас корпус", "type", "Практикалық кабинет", "subject", "Қауіпсіздік", "status", "Бос")
        ));
    }
}
