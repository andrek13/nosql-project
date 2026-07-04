package sk.upjs.nosql.mongorepository;

import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;

public interface StudentRepository extends CrudRepository<StudentMongo, Long> {

    List<StudentMongo> findByPriezvisko(String priezvisko);
    List<StudentName> findBySkratkaakadtitul(String titul);
   // List<StudentMongo> test2(String skratka, LocalDate koniecRoka);
    @Query("{ 'studium': { $elemMatch: { "
            + "'studijnyProgram.skratka': ?0, "
            + "'zaciatokStudia': { $lte: ?2 }, "
            + "$or: [ { 'koniecStudia': null }, { 'koniecStudia': { $gte: ?1 } } ] "
            + "} } }")
    List<StudentMongo> findStudentsInProgramDuringYear(String programSkratka,
                                                       LocalDate queryStart,
                                                       LocalDate queryEnd);


}
