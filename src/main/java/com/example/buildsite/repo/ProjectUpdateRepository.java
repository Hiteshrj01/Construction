package com.example.buildsite.repo;
import com.example.buildsite.model.ProjectUpdate; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ProjectUpdateRepository extends JpaRepository<ProjectUpdate,Long>{List<ProjectUpdate> findAllByOrderByCreatedAtDesc();}