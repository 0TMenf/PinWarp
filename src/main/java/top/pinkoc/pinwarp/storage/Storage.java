package top.pinkoc.pinwarp.storage;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import top.pinkoc.pinwarp.Warp;

/** 地标存储抽象层：YAML / SQLite / MySQL 可切换 */
public interface Storage {
    /** 存储类型名（yaml / sqlite / mysql） */
    String type();

    /** 加载全部地标与评分到缓存 */
    void loadAll(Map<String, Warp> warps, Map<String, Map<UUID, Integer>> ratings) throws Exception;

    /** 保存（upsert）单个地标 */
    void save(Warp warp);

    /** 删除单个地标 */
    void delete(String name);

    /** 重命名地标 */
    void rename(String oldName, String newName);

    /** 全量保存 */
    void saveAll(Collection<Warp> warps);

    /** 保存单条评分（0 = 删除评分） */
    void saveRating(String warpName, UUID player, int stars);

    /** 标记该存储的数据已迁移走（重命名文件/表，避免重复迁移） */
    void markMigrated();

    /** 关闭连接等清理 */
    void close();
}
