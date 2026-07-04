package sk.upjs.nosql.mongorepository;

import lombok.*;
import nosql.aislike.entity.Student;
import nosql.aislike.entity.Studium;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "studenti")
public class StudentMongo {
    @Id
    private Long id;
    private String meno;
    private String priezvisko;
    private char kodpohlavie;
    private String skratkaakadtitul;
    private List<StudiumMongo> studium = new ArrayList<>();

    public  StudentMongo(Student student) {
        this.id = student.getId();
        this.meno = student.getMeno();
        this.priezvisko = student.getPriezvisko();
        this.kodpohlavie = student.getKodpohlavie();
        this.skratkaakadtitul = student.getSkratkaakadtitul();
        List<StudiumMongo> studiumMongoList = new ArrayList<>();
        for (Studium stud : student.getStudium()) {
            studiumMongoList.add(StudiumMongo.fromStudium(stud));
        }
        this.studium = studiumMongoList;
    }

}
