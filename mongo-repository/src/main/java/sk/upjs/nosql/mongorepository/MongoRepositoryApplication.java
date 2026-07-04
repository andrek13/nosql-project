package sk.upjs.nosql.mongorepository;

import nosql.aislike.DaoFactory;
import nosql.aislike.StudentDao;
import nosql.aislike.entity.Student;
import org.bson.Document;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
public class MongoRepositoryApplication {

	public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(MongoRepositoryApplication.class, args);
        StudentRepository studentRepository = context.getBean(StudentRepository.class);
        StudentDao studentDao = DaoFactory.INSTANCE.getStudentDao();
        List<Student> students = studentDao.getAll();
        studentRepository.deleteAll();
        List<StudentMongo> studentsMongo = students.stream()
                .map(student -> new StudentMongo(student)).toList();
       // SpringApplication.run(MongoRepositoryApplication.class, args);

        studentRepository.saveAll(studentsMongo);

        var allStudents = studentRepository.findAll();
        System.out.println("All students:");
        for (StudentMongo student : allStudents) {
            System.out.println(student);
        }


        // Uloha 1)
        System.out.println("1) Študenti s daným priezviskom");
       var priezvisko = studentRepository.findByPriezvisko("Hakuk");

       System.out.println(priezvisko);

        System.out.println("Projekcia:");

        var projekcia = studentRepository.findBySkratkaakadtitul("RNDr.");
        projekcia.forEach(s ->
                System.out.println(s.getMeno() + " " + s.getPriezvisko()) );

        // Uloha 2)
        System.out.println("2) Študenti programu v danom roku");
        String programSkratka = "I";

        int rok = 1999;
        LocalDate start = LocalDate.of(rok, 9, 1);
        LocalDate end =LocalDate.of(rok+1, 8, 31);
        List<StudentMongo> studujuci = studentRepository.findStudentsInProgramDuringYear(
                programSkratka,
                start,
                end);
        System.out.println("Program " + programSkratka + " v roku " + rok + " študovalo "
                + studujuci.size() + " študentov:");
        for (StudentMongo s : studujuci) {
            System.out.println("  " + s);
        }

        IndexService indexService = context.getBean(IndexService.class);


        // Uloha 3)

        System.out.println(" 3) Porovnanie času dopytu bez indexu a s indexom");
        String program = "I";
        indexService.vymazIndex();      // istota, že meriame naozaj bez indexu
        indexService.porovnaj(program);

        StatisticsService statisticsService = context.getBean(StatisticsService.class);

        //Uloha 4)

        System.out.println(" 4) Počty študentov podľa rokov a programov");
        List<Document> tabulka = statisticsService.getPoctyStudentovPodlaRokaAProgramu();
        System.out.printf("%-6s | %-15s | %s%n", "Rok", "Program", "Počet");
        System.out.println("---------------------------------------");
        for (Document riadok : tabulka) {
            System.out.printf("%-6d | %-15s | %d%n",
                    riadok.getInteger("rok"),
                    riadok.getString("studijnyProgram"),
                    riadok.getInteger("pocet"));
        }

	}

}
