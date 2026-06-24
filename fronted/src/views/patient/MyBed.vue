<!--
 * 住院信息
-->
<template>
    <div>
        <el-card>
            <el-table size="small" :data="bedData" border stripe>
                <el-table-column label="床号" prop="bId"></el-table-column>
                <el-table-column label="用户id" prop="pId"></el-table-column>
                <el-table-column label="医生id" prop="dId"></el-table-column>
                <el-table-column label="原因" prop="bReason"></el-table-column>
                <el-table-column label="开始时间" prop="bStart"></el-table-column>
                <el-table-column label="操作" width="120" fixed="right">
                    <template slot-scope="scope">
                        <el-button
                            size="mini"
                            type="danger"
                            @click="deleteClick(scope.row.bId)"
                            style="font-size: 12px;"
                        >
                            <i class="iconfont icon-delete-button" style="font-size: 12px;"></i> 删除
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>
        </el-card>
    </div>
</template>
<script>
import jwtDecode from "jwt-decode";
import request from "@/utils/request.js";
import { getToken } from "@/utils/storage.js";
export default {
    name: "MyBed",
    data() {
        return {
            bedData:[],
            userId:1,
        }
    },
    methods: {
        //请求病床信息
        requestBed(){
            request.get("bed/findBedByPid", {
                params: {
                    pId: this.userId
                }
            })
            .then(res => {
                if(res.data.status !== 200)
                return this.$message.error("请求数据失败");
                this.bedData = res.data.data;
            })

        },
         //token解码
        tokenDecode(token){
          if (token !== null)
          return jwtDecode(token);
        },
        //删除住院记录
        deleteClick(bId) {
            this.$confirm('此操作将删除该住院记录, 是否继续?', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                request.get("bed/deleteBed", {
                    params: {
                        bId: bId
                    }
                })
                .then(res => {
                    if(res.data.status !== 200) {
                        return this.$message.error("删除失败");
                    }
                    this.$message({
                        type: 'success',
                        message: '删除成功!'
                    });
                    // 重新加载数据
                    this.requestBed();
                })
                .catch(err => {
                    this.$message.error("删除失败，请重试");
                });
            }).catch(() => {
                this.$message({
                    type: 'info',
                    message: '已取消删除'
                });
            });
        }

    },
  created(){
     // 解码token
      this.userId = this.tokenDecode(getToken()).pId;
      this.requestBed();
  }
}
</script>