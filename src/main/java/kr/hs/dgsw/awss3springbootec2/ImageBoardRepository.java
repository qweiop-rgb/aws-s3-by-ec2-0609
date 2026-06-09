package kr.hs.dgsw.awss3springbootec2;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageBoardRepository extends JpaRepository<ImageBoard, Long> {
}
