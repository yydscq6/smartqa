package com.smartqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartqa.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Chunk Vector Entity for vector search
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chunk_vector")
public class ChunkVector extends BaseEntity {

    private Long chunkId;

    private Long docId;

    private Long kbId;

    /** Vector data stored as JSON array */
    private String vectorData;

    /** Vector dimensions */
    private Integer dimensions;
}