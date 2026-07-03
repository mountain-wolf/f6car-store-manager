package com.f6car.mapper;

import com.f6car.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

@Mapper
public interface VehicleMapper {

    /**根据车牌号获取车辆 id
     * @param plateNumber
     * @return
     */
    @Select("select id from vehicle where plate_number = #{plateNumber} and isdeleted = 0")
    Long getIdByPlateNumber(String plateNumber);

    /**插入车辆（回写自增 id）
     * @param vehicle
     * @return
     */
    void insert(Vehicle vehicle);

    /**根据车牌号更新车主信息
     * @param plateNumber
     * @param ownerName
     * @param phone
     * @param vinCode
     * @param carModel
     * @param mileage
     * @return
     */
    void updateByPlateNumber(@Param("plateNumber") String plateNumber,
                             @Param("ownerName")   String ownerName,
                             @Param("phone")        String phone,
                             @Param("vinCode")      String vinCode,
                             @Param("carModel")     String carModel,
                             @Param("mileage")      BigDecimal mileage);
}
