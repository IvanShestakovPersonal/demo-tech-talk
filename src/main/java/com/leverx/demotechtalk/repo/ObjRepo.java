package com.leverx.demotechtalk.repo;

import com.leverx.demotechtalk.data.Obj;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ObjRepo extends JpaRepository<Obj, Long> {
    
    // Bad practice: inefficient query fetching all records
    @Query("SELECT o FROM Obj o")
    List<Obj> getAllObjs();
    
    // Bad practice: inconsistent naming
    List<Obj> findByName(String nm);
    
    // Bad practice: overly complex query when Spring Data JPA could handle it
    @Query("SELECT o FROM Obj o WHERE o.isActive = true AND o.value > ?1")
    List<Obj> findActiveObjsWithValueGreaterThan(Double val);
    
    // Bad practice: using native query unnecessarily
    @Query(value = "SELECT * FROM DATA WHERE dt BETWEEN ?1 AND ?2", nativeQuery = true)
    List<Obj> findByDateBetween(Date start, Date end);
    
    // Bad practice: inefficient query that could use pagination
    @Query("SELECT o FROM Obj o ORDER BY o.value DESC")
    List<Obj> findAllOrderByValueDesc();
    
    // Bad practice: mixing concerns in repository
    default void updateStatus(Long id, String status) {
        Obj obj = findById(id).orElse(null);
        if (obj != null) {
            obj.status = status;
            save(obj);
        }
    }
}