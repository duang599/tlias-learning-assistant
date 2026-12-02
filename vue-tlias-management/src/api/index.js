import { http, request } from './http'

export const authApi = {
  login: (credentials) => http.post('/login', credentials),
}

export const deptApi = {
  list: () => http.get('/depts'),
  add: (name) => http.post('/depts', { name }),
  update: (id, name) => http.put('/depts', { id, name }),
  remove: (id) => http.delete('/depts', { id }),
}

export const empApi = {
  page: (params) =>
    http.get('/emps', {
      page: params.page,
      pageSize: params.pageSize,
      name: params.name,
      gender: params.gender,
      begin: params.begin,
      end: params.end,
    }),
  add: (emp) => http.post('/emps', emp),
  get: (id) => http.get(`/emps/${id}`),
  update: (emp) => http.put('/emps', emp),
  remove: (ids) => http.delete('/emps', { ids: ids.join(',') }),
  upload: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request('POST', '/upload', { formData })
  },
}

export const clazzApi = {
  list: () => http.get('/clazzs'),
  get: (id) => http.get(`/clazzs/${id}`),
  add: (clazz) => http.post('/clazzs', clazz),
  update: (clazz) => http.put('/clazzs', clazz),
  remove: (id) => http.delete('/clazzs', { id }),
}

export const studentApi = {
  page: (params) =>
    http.get('/students', {
      page: params.page,
      pageSize: params.pageSize,
      name: params.name,
      gender: params.gender,
      clazzId: params.clazzId,
      begin: params.begin,
      end: params.end,
    }),
  add: (student) => http.post('/students', student),
  get: (id) => http.get(`/students/${id}`),
  update: (student) => http.put('/students', student),
  remove: (ids) => http.delete('/students', { ids: ids.join(',') }),
  violation: (data) => http.put('/students/violation', data),
}

export const reportApi = {
  empJobData: () => http.get('/report/empJobData'),
  empGenderData: () => http.get('/report/empGenderData'),
  studentCountData: () => http.get('/report/studentCountData'),
  studentDegreeData: () => http.get('/report/studentDegreeData'),
}
