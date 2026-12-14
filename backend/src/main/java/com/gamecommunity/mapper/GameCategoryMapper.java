package com.gamecommunity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gamecommunity.entity.GameCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GameCategoryMapper extends BaseMapper<GameCategory> {
}
