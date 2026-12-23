package dev.lumenmp.client.rank.type;

import java.util.List;
import java.util.Optional;

public interface RankTypeService {

    RankType createRankType(final RankType rankType);

    RankType saveRankType(final RankType rankType);

    void deleteRankType(final String id);

    List<RankType> findRankTypes();

    Optional<RankType> findRankTypeById(final String id);
}
