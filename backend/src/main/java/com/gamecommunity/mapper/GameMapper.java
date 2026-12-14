package com.gamecommunity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gamecommunity.entity.Game;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GameMapper extends BaseMapper<Game> {
}
