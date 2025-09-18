import Swal from 'sweetalert2'

// SweetAlert2 工具函數
export const swal = {
  // 成功通知
  success(title, text = '') {
    return Swal.fire({
      icon: 'success',
      title,
      text,
      confirmButtonText: '確定'
    })
  },

  // 錯誤通知
  error(title, text = '') {
    return Swal.fire({
      icon: 'error',
      title,
      text,
      confirmButtonText: '確定'
    })
  },

  // 警告通知
  warning(title, text = '') {
    return Swal.fire({
      icon: 'warning',
      title,
      text,
      confirmButtonText: '確定'
    })
  },

  // 資訊通知
  info(title, text = '') {
    return Swal.fire({
      icon: 'info',
      title,
      text,
      confirmButtonText: '確定'
    })
  },

  // 確認對話框
  confirm(title, text = '', confirmText = '確定', cancelText = '取消') {
    return Swal.fire({
      title,
      text,
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: confirmText,
      cancelButtonText: cancelText,
      reverseButtons: true
    })
  },

  // 載入中
  loading(title = '載入中...') {
    return Swal.fire({
      title,
      allowOutsideClick: false,
      didOpen: () => {
        Swal.showLoading()
      }
    })
  },

  // 關閉
  close() {
    Swal.close()
  }
}

export default swal
