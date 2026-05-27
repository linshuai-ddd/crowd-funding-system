<template>
  <div class="start-project-container">

    <el-page-header @back="$router.push('/')" content="发起众筹" title="返回首页" style="margin-bottom: 20px;"></el-page-header>

    <el-card>
      <el-steps :active="activeStep" align-center finish-status="success" style="margin-bottom: 40px;">
        <el-step title="基本信息" description="身份认证"></el-step>
        <el-step title="项目信息" description="核心要素"></el-step>
        <el-step title="详细描述" description="图文介绍"></el-step>
        <el-step title="回报设置" description="回馈支持者"></el-step>
      </el-steps>

      <div v-show="activeStep === 0" class="step-content">
        <h3 class="step-title">选择你的身份类型</h3>
        <el-form :model="form.basic" ref="basicForm" :rules="rules.basic" label-width="120px">
          <el-form-item label="身份类型" prop="identityType">
            <el-radio-group v-model="form.basic.identityType">
              <el-radio-button label="personal">个人</el-radio-button>
              <el-radio-button label="org">机构</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="姓名" prop="realName">
            <el-input v-model="form.basic.realName" placeholder="请输入真实姓名" style="width: 300px;"></el-input>
          </el-form-item>
          <el-form-item label="身份证号" prop="identityNum">
            <el-input v-model="form.basic.identityNum" placeholder="请输入二代身份证号码" style="width: 300px;"></el-input>
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.basic.phone" placeholder="请输入手机号码" style="width: 300px;"></el-input>
          </el-form-item>
          <el-form-item label="上传证件" required>
            <div class="id-card-upload-box">
              <div class="upload-item">
                <el-upload
                    class="avatar-uploader"
                    action="/api/common/upload"
                    :show-file-list="false"
                    :on-success="(res) => handleUploadSuccess(res, 'identityImageFront')">
                  <img v-if="form.basic.identityImageFront" :src="getImageUrl(form.basic.identityImageFront)" class="avatar">
                  <div v-else class="upload-placeholder">
                    <i class="el-icon-plus"></i>
                    <span>个人身份-正面</span>
                  </div>
                </el-upload>
              </div>
              <div class="upload-item">
                <el-upload
                    class="avatar-uploader"
                    action="/api/common/upload"
                    :show-file-list="false"
                    :on-success="(res) => handleUploadSuccess(res, 'identityImageBack')">
                  <img v-if="form.basic.identityImageBack" :src="getImageUrl(form.basic.identityImageBack)" class="avatar">
                  <div v-else class="upload-placeholder">
                    <i class="el-icon-plus"></i>
                    <span>个人身份-反面</span>
                  </div>
                </el-upload>
              </div>
            </div>
          </el-form-item>
        </el-form>
      </div>

      <div v-show="activeStep === 1" class="step-content">
        <h3 class="step-title">创建你的详细信息</h3>
        <el-form :model="form.project" ref="projectForm" :rules="rules.project" label-width="120px">

          <el-form-item label="项目类型" prop="projectCategory">
            <el-radio-group v-model="form.project.projectCategory">
              <el-radio-button label="公益众筹">公益</el-radio-button>
              <el-radio-button label="农业">农业</el-radio-button>
              <el-radio-button label="出版">出版</el-radio-button>
              <el-radio-button label="娱乐">娱乐</el-radio-button>
              <el-radio-button label="艺术">艺术</el-radio-button>
              <el-radio-button label="科技">科技</el-radio-button>
              <el-radio-button label="设计">设计</el-radio-button>
              <el-radio-button label="其他">其他</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="设置封面" prop="headerImage">
            <el-upload
                class="cover-uploader"
                action="/api/common/upload"
                :show-file-list="false"
                :on-success="(res) => handleUploadSuccess(res, 'headerImage')">
              <img v-if="form.project.headerImage" :src="getImageUrl(form.project.headerImage)" class="cover-img">
              <div v-else class="cover-placeholder">
                <i class="el-icon-plus"></i>
                <div>建议尺寸 640x480</div>
              </div>
            </el-upload>
          </el-form-item>

          <el-form-item label="项目标题" prop="projectName">
            <el-input v-model="form.project.projectName" placeholder="给项目起个好听的名字"></el-input>
          </el-form-item>

          <el-form-item label="筹款目的" prop="projectDescription">
            <el-input type="textarea" :rows="3" v-model="form.project.projectDescription" placeholder="一句话介绍你的项目"></el-input>
          </el-form-item>

          <el-form-item label="筹资金额" prop="money">
            <el-input-number v-model="form.project.money" :min="0.0001" :precision="4" :step="0.1"></el-input-number> ETH
          </el-form-item>

          <el-form-item label="筹资天数" prop="day">
            <el-input-number v-model="form.project.day" :min="1" :max="90"></el-input-number> 天
          </el-form-item>

        </el-form>
      </div>

      <div v-show="activeStep === 2" class="step-content">
        <h3 class="step-title">编辑项目详细详情</h3>
        <el-alert title="图文并茂的详情能增加信任度" type="info" show-icon style="margin-bottom: 20px;"></el-alert>
        <div v-for="(item, index) in form.details" :key="index" class="detail-block">
          <div v-if="item.type === 'text'" class="block-item">
            <el-input type="textarea" :rows="4" v-model="item.value" placeholder="请输入段落内容..."></el-input>
            <el-button type="text" icon="el-icon-delete" class="del-btn" @click="removeDetailBlock(index)">删除</el-button>
          </div>
          <div v-if="item.type === 'image'" class="block-item">
            <el-upload
                class="detail-uploader"
                action="/api/common/upload"
                :show-file-list="false"
                :on-success="(res) => handleDetailImgSuccess(res, index)">
              <img v-if="item.value" :src="getImageUrl(item.value)" style="max-width: 100%;">
              <div v-else class="detail-img-placeholder">
                <i class="el-icon-picture"></i> 点击上传详情图
              </div>
            </el-upload>
            <el-button type="text" icon="el-icon-delete" class="del-btn" @click="removeDetailBlock(index)">删除</el-button>
          </div>
        </div>
        <div class="detail-actions">
          <el-button icon="el-icon-edit" @click="addDetailBlock('text')">添加文本</el-button>
          <el-button icon="el-icon-picture" @click="addDetailBlock('image')">上传图片</el-button>
        </div>
      </div>

      <div v-show="activeStep === 3" class="step-content">
        <h3 class="step-title">设置你的回报信息</h3>
        <div v-for="(ret, index) in form.returns" :key="index" class="return-card">
          <div class="return-header">
            <span class="return-idx">回报 {{ index + 1 }}</span>
            <el-button type="danger" size="mini" icon="el-icon-delete" circle @click="removeReturn(index)" v-if="form.returns.length > 1"></el-button>
          </div>
          <el-form label-width="100px" size="small">
            <el-form-item label="回报类型">
              <el-radio-group v-model="ret.type">
                <el-radio :label="0">实物回报(需邮寄)</el-radio>
                <el-radio :label="1">虚拟回报(无需邮寄)</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="支持金额">
              <el-input-number v-model="ret.supportMoney" :precision="4" :step="0.01" style="width: 150px;"></el-input-number> ETH
            </el-form-item>
            <el-form-item label="回报标题">
              <el-input v-model="ret.title" placeholder="如：感谢信一份"></el-input>
            </el-form-item>
            <el-form-item label="回报内容">
              <el-input type="textarea" v-model="ret.content" placeholder="详细描述回报内容"></el-input>
            </el-form-item>
            <el-row>
              <el-col :span="12">
                <el-form-item label="回报时间">
                  <el-input-number v-model="ret.returnDays" :min="0" style="width: 120px;"></el-input-number> 天
                  <span class="tips">项目结束后多少天发货</span>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="运费">
                  <el-input-number v-model="ret.freight" :min="0" style="width: 120px;"></el-input-number> 元
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="限额(0不限)">
                  <el-input-number v-model="ret.count" :min="0" style="width: 120px;"></el-input-number>
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>
        <el-button type="primary" plain style="width: 100%; margin-top: 10px; border-style: dashed;" icon="el-icon-plus" @click="addReturn">继续添加新的回报</el-button>
      </div>

      <div class="footer-actions">
        <el-button v-if="activeStep > 0" @click="prevStep">上一步</el-button>
        <el-button v-if="activeStep < 3" type="primary" @click="nextStep">下一步</el-button>
        <el-button v-if="activeStep === 3" type="primary" :loading="loading" @click="submitAll">
          {{ loading ? 'Web3上链中...' : '提交审核' }}
        </el-button>
      </div>

    </el-card>
  </div>
</template>

<script>
import Web3 from 'web3';
import { getContractConfig } from '@/utils/contractLoader';

export default {
  data() {
    return {
      activeStep: 0,
      loading: false,
      contractAddress: null,
      contractAbi: null,
      form: {
        basic: {
          identityType: 'personal',
          realName: '',
          identityNum: '',
          phone: '',
          identityImageFront: '',
          identityImageBack: ''
        },
        project: {
          // 【修改点】变量名改为 projectCategory，与后端 DTO/Entity 一致
          projectCategory: '公益众筹',
          projectName: '',
          projectDescription: '',
          headerImage: '',
          money: 1.0,
          day: 30
        },
        details: [
          { type: 'text', value: '' },
        ],
        returns: [
          { type: 0, supportMoney: 0.1, title: '', content: '', returnDays: 15, freight: 0, count: 0 }
        ]
      },
      rules: {
        basic: {
          realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
          identityNum: [{ required: true, message: '请输入身份证号', trigger: 'blur' }],
          phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
        },
        project: {
          projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
          headerImage: [{ required: true, message: '请上传封面图', trigger: 'change' }],
          money: [{ required: true, message: '请输入金额', trigger: 'blur' }],
          // 【修改点】校验规则 key 也要对应
          projectCategory: [{ required: true, message: '请选择类型', trigger: 'change' }]
        }
      }
    };
  },
  mounted() {
    this.loadContract();
  },
  methods: {
    async loadContract() {
      const config = await getContractConfig();
      this.contractAddress = config.address;
      this.contractAbi = config.abi;
    },
    getImageUrl(path) {
      return path ? '/api' + path : '';
    },
    handleUploadSuccess(res, field) {
      if(res.code === 200) {
        if(this.activeStep === 0) {
          this.form.basic[field] = res.data;
        } else if (this.activeStep === 1) {
          this.form.project[field] = res.data;
        }
        this.$message.success("上传成功");
      }
    },
    addDetailBlock(type) {
      this.form.details.push({ type: type, value: '' });
    },
    removeDetailBlock(index) {
      this.form.details.splice(index, 1);
    },
    handleDetailImgSuccess(res, index) {
      if(res.code === 200) {
        this.form.details[index].value = res.data;
      }
    },
    addReturn() {
      this.form.returns.push({ type: 0, supportMoney: 0.1, title: '', content: '', returnDays: 30, freight: 0, count: 0 });
    },
    removeReturn(index) {
      this.form.returns.splice(index, 1);
    },
    nextStep() {
      if(this.activeStep === 0) {
        this.$refs.basicForm.validate(valid => { if(valid) this.activeStep++; });
      } else if (this.activeStep === 1) {
        this.$refs.projectForm.validate(valid => { if(valid) this.activeStep++; });
      } else {
        this.activeStep++;
      }
    },
    prevStep() {
      if(this.activeStep > 0) this.activeStep--;
    },
    async submitAll() {
      const userStr = localStorage.getItem("user");
      if(!userStr) return this.$router.push('/login');
      const user = JSON.parse(userStr);

      if (typeof window.ethereum === 'undefined') {
        return this.$message.warning("请安装 MetaMask 插件");
      }

      this.loading = true;
      try {
        const web3 = new Web3(window.ethereum);
        await window.ethereum.request({ method: 'eth_requestAccounts' });
        const accounts = await web3.eth.getAccounts();

        const contract = new web3.eth.Contract(
            this.contractAbi,
            this.contractAddress
        );

        const goalWei = web3.utils.toWei(this.form.project.money.toString(), 'ether');
        const startAt = Math.floor(Date.now() / 1000) + 60;
        const endAt = startAt + (this.form.project.day * 24 * 60 * 60);

        await contract.methods.launch(goalWei, startAt, endAt).send({ from: accounts[0] });
        this.$message.success("链上发布成功！正在保存详细数据...");

        const submitData = {
          userId: user.id,
          // 展开 basic
          ...this.form.basic,
          // 展开 project (现在包含了 projectCategory)
          ...this.form.project,
          // 详情 JSON
          projectDetailsJson: JSON.stringify(this.form.details),
          // 回报列表
          returnList: this.form.returns
        };

        const res = await this.$http.post('/project/create', submitData);
        if(res.data.code === 200) {
          this.$alert('项目提交成功，等待管理员审核', '成功', {
            confirmButtonText: '确定',
            callback: () => {
              this.$router.push('/');
            }
          });
        } else {
          this.$message.error(res.data.msg);
        }

      } catch (e) {
        console.error(e);
        this.$message.error("发布失败：" + (e.message || "未知错误"));
      } finally {
        this.loading = false;
      }
    }
  }
}
</script>

<style scoped>
.start-project-container { width: 900px; margin: 30px auto; }
.step-content { min-height: 400px; padding: 20px 50px; }
.step-title { margin-bottom: 30px; border-left: 4px solid #409EFF; padding-left: 10px; font-size: 18px; }
.id-card-upload-box { display: flex; gap: 20px; }
.upload-item { text-align: center; }
.upload-placeholder { width: 240px; height: 150px; background: #f5f7fa; border: 1px dashed #d9d9d9; display: flex; flex-direction: column; justify-content: center; align-items: center; color: #999; cursor: pointer; border-radius: 6px; }
.avatar { width: 240px; height: 150px; object-fit: cover; border-radius: 6px; }
.cover-uploader .cover-placeholder { width: 320px; height: 240px; background: #f5f7fa; border: 1px dashed #d9d9d9; display: flex; flex-direction: column; justify-content: center; align-items: center; cursor: pointer; color: #999; }
.cover-img { width: 320px; height: 240px; object-fit: cover; }
.detail-block { margin-bottom: 15px; position: relative; border: 1px dashed #eee; padding: 10px; }
.block-item { position: relative; }
.del-btn { position: absolute; right: 0; top: -35px; color: #F56C6C; }
.detail-img-placeholder { width: 100%; height: 200px; background: #f9f9f9; display: flex; justify-content: center; align-items: center; cursor: pointer; color: #aaa; }
.detail-actions { text-align: center; margin-top: 20px; border-top: 1px solid #eee; padding-top: 20px; }
.return-card { background: #fcfcfc; border: 1px solid #ebeef5; padding: 20px; margin-bottom: 20px; border-radius: 4px; position: relative; }
.return-header { display: flex; justify-content: space-between; margin-bottom: 15px; border-bottom: 1px solid #eee; padding-bottom: 10px; }
.return-idx { font-weight: bold; color: #606266; }
.tips { font-size: 12px; color: #999; margin-left: 10px; }
.footer-actions { text-align: center; margin-top: 40px; border-top: 1px solid #eee; padding-top: 20px; }
</style>