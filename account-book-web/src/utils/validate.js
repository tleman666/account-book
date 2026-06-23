export const usernameRules = [
  { required: true, message: '请输入用户名', trigger: 'blur' }
]

export const passwordRules = [
  { required: true, message: '请输入密码', trigger: 'blur' },
  { min: 6, max: 20, message: '密码长度为 6～20 位', trigger: 'blur' }
]

export const confirmPasswordRules = (getPassword) => [
  { required: true, message: '请确认密码', trigger: 'blur' },
  {
    validator: (_rule, value, callback) => {
      if (value !== getPassword()) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  }
]

export const categoryNameRules = [
  { required: true, message: '请输入分类名称', trigger: 'blur' }
]

export const categoryTypeRules = [
  { required: true, message: '请选择收支类型', trigger: 'change' }
]

export const billAmountRules = [
  { required: true, message: '请输入金额', trigger: 'blur' }
]

export const billTypeRules = [
  { required: true, message: '请选择收支类型', trigger: 'change' }
]

export const billDateRules = [
  { required: true, message: '请选择账单日期', trigger: 'change' }
]

export const billCategoryRules = [
  { required: true, message: '请选择分类', trigger: 'change' }
]
