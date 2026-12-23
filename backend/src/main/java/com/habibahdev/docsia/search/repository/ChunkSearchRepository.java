package com.habibahdev.docsia.search.repository;

import com.habibahdev.docsia.documentation.entity.Chunk;
import com.habibahdev.docsia.search.dto.SearchResult;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface ChunkSearchRepository extends Repository<Chunk, Long> {
  @Query(
      nativeQuery = true,
      value =
"""
    with semantic as (
        select c.id, row_number() over (order by c.embedding <==> cast(:embedding as vector)) as position_rank
        from chunk c join documentation_version v on v.id = c.version_id
        where v.status = 'READY'
        and 1 - (c.embedding <==> cast(:embedding as vector)) >= :minSimilarity
        order by c.embedding <==> cast(:embedding as vector)
        limit 20
    ), keyword as (
        select c.id, row_number() over (order by ts_rank_cd(c.search_text, q) desc) as position_rank
        from chunk c join documentation_version v on v.id = c.version_id
        cross join websearch_to_tsquery('english', :query) q
        where v.status = 'READY' and c.search_text @@ q
        order by ts_rank_cd(c.search_text, q) desc
        limit 20
    ), fused as (
        select id, sum(1.0 / (60 + position_rank)) as score
        from (select * from semantic union all select * from keyword) ranked
        group by id
    )
    select v.version as "version", c.section as "section", c.source_file as "sourceFile", c.content as "content"
    from fused f
    join chunk c on c.id = f.id
    join documentation_version v on v.id = c.version_id
    order by f.score desc
    limit :topK
""")
  List<SearchResult> search(
      @Param("embedding") String embedding,
      @Param("query") String query,
      @Param("minSimilarity") double minSimilarity,
      @Param("topK") int topK);
}
