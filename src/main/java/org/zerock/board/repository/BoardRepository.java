package org.zerock.board.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.data.repository.query.Param;
import org.zerock.board.entity.Board;
import org.zerock.board.entity.Member;

import com.querydsl.core.types.Predicate;

import java.util.List;

public interface BoardRepository extends JpaRepository<Board, Long>, QuerydslPredicateExecutor<Board> {

	 @Query("select b, w from Board b left join b.writer w where b.bno =:bno")
	 Object getBoardWithWriter(@Param("bno") Long bno);

	 @Query("SELECT b, w " +
	        "FROM Board b " +
	        "LEFT JOIN b.writer w " +
	        "GROUP BY b")
	 Page<Object[]> getBoardWithReplyCount(Pageable pageable);

	 @Query("SELECT b, w " +
	        "FROM Board b " +
	        "LEFT JOIN b.writer w " +
	        "WHERE b.bno = :bno")
	 Object getBoardByBno(@Param("bno") Long bno);

}
