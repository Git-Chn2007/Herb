package io.chn.herb.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.chn.herb.auth.po.UserProfile;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfile> {
}
